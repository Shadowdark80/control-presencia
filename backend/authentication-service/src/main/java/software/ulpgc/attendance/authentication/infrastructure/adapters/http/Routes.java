package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;

class Routes {
    private final Javalin app;
    private final Gson gson;

    Routes(Javalin app, Gson gson) {
        this.app = app;
        this.gson = gson;
    }

    Routes get(String path, CommandFactory factory) {
        app.get(path, context -> run(context, factory));
        return this;
    }

    Routes post(String path, CommandFactory factory) {
        app.post(path, context -> run(context, factory));
        return this;
    }

    Routes put(String path, CommandFactory factory) {
        app.put(path, context -> run(context, factory));
        return this;
    }

    private void run(Context context, CommandFactory factory) {
        factory.create(new JavalinInput(context, gson), new JavalinOutput(context, gson)).execute();
    }
}
