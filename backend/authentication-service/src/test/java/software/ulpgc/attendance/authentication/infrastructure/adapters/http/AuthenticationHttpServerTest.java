package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

import com.google.gson.Gson;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.authentication.FakeEmployeeDirectory;
import software.ulpgc.attendance.authentication.TestApplication;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationHttpServerTest {
    private final TestApplication app = new TestApplication();
    private final AuthenticationHttpServer server = new AuthenticationHttpServer(app.services, new Gson()).start(0);

    @AfterEach
    void stop() {
        server.stop();
    }

    private HttpResponse<String> send(String method, String path, String token, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + path))
                .header("Authorization", "Bearer " + token).method(method, HttpRequest.BodyPublishers.ofString(body)).build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    private void assertReply(int status, String text, HttpResponse<String> response) {
        assertEquals(status, response.statusCode(), response.body());
        assertTrue(response.body().contains(text), response.body());
    }

    @Test
    void logsInAndShowsTheIdentity() throws Exception {
        assertReply(200, "UP", send("GET", "/health", "", ""));
        assertReply(200, "\"role\":\"OWNER\"", send("POST", "/api/auth/login", "", "{\"username\":\"boss\",\"password\":\"a-fake-password\"}"));
        assertReply(200, "\"username\":\"boss\"", send("GET", "/api/auth/me", app.login("boss").token(), ""));
    }

    @Test
    void managesAccounts() throws Exception {
        String owner = app.login("boss").token();
        String ana = "{\"employeeId\":\"" + FakeEmployeeDirectory.ANA + "\",\"username\":\"ana\",\"password\":\"a-fake-password\",\"role\":\"employee\"}";
        assertReply(201, "EMPLOYEE", send("POST", "/api/auth/accounts", owner, ana));
        assertReply(200, "ana", send("GET", "/api/auth/accounts", owner, ""));
        assertReply(200, "MANAGER", send("PUT", "/api/auth/accounts/" + FakeEmployeeDirectory.ANA + "/role", owner, "{\"role\":\"MANAGER\"}"));
        assertReply(200, "ROLE_CHANGED", send("GET", "/api/auth/events", owner, ""));
        assertReply(403, "OWNER", send("GET", "/api/auth/events", app.login("ana").token(), ""));
    }

    @Test
    void changesThePassword() throws Exception {
        String body = "{\"currentPassword\":\"a-fake-password\",\"newPassword\":\"another-fake-one\"}";
        assertReply(200, "boss", send("PUT", "/api/auth/me/password", app.login("boss").token(), body));
        assertReply(401, "Invalid username or password", send("POST", "/api/auth/login", "", "{\"username\":\"boss\",\"password\":\"a-fake-password\"}"));
    }

    @Test
    void translatesErrors() throws Exception {
        assertReply(401, "token", send("GET", "/api/auth/me", "forged", ""));
        assertReply(400, "", send("POST", "/api/auth/login", "", "{broken"));
        assertReply(400, "username is required", send("POST", "/api/auth/login", "", "{}"));
        assertReply(400, "body is required", send("POST", "/api/auth/login", "", ""));
    }
}
