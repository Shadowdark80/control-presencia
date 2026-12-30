package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.http.Context;

class JavalinOutput implements Output {
    private final Context context;
    private final Gson gson;

    JavalinOutput(Context context, Gson gson) {
        this.context = context;
        this.gson = gson;
    }

    @Override
    public void reply(int status, Object body) {
        context.status(status).contentType("application/json").result(gson.toJson(body));
    }
}
