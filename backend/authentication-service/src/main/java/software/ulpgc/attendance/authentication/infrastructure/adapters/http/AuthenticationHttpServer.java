package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands.ChangePasswordCommand;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands.ChangeRoleCommand;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands.CreateAccountCommand;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands.HealthCommand;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands.ListAccountsCommand;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands.ListEventsCommand;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands.LoginCommand;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands.ShowIdentityCommand;

public class AuthenticationHttpServer {
    private final Javalin app = Javalin.create(config -> config.showJavalinBanner = false);

    public AuthenticationHttpServer(Services services, Gson gson) {
        register(new Routes(app, gson), services);
        new ErrorHandler(gson).register(app);
    }

    private static void register(Routes routes, Services services) {
        routes.get("/health", (in, out) -> new HealthCommand(out))
                .post("/api/auth/login", (in, out) -> new LoginCommand(services, in, out))
                .get("/api/auth/me", (in, out) -> new ShowIdentityCommand(services, in, out))
                .put("/api/auth/me/password", (in, out) -> new ChangePasswordCommand(services, in, out))
                .post("/api/auth/accounts", (in, out) -> new CreateAccountCommand(services, in, out))
                .get("/api/auth/accounts", (in, out) -> new ListAccountsCommand(services, in, out))
                .put("/api/auth/accounts/{employeeId}/role", (in, out) -> new ChangeRoleCommand(services, in, out))
                .get("/api/auth/events", (in, out) -> new ListEventsCommand(services, in, out));
    }

    public AuthenticationHttpServer start(int port) {
        app.start(port);
        return this;
    }

    public int port() {
        return app.port();
    }

    public void stop() {
        app.stop();
    }
}
