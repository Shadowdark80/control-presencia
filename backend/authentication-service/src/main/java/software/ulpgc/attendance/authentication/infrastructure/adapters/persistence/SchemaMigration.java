package software.ulpgc.attendance.authentication.infrastructure.adapters.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class SchemaMigration {
    private static final String SCRIPT = "/db/V1__create_accounts.sql";

    private SchemaMigration() {
    }

    public static Database apply(Database database) {
        List<String> statements = statementsOf(read());
        database.inTransaction(connection -> {
            for (String statement : statements) Sql.of(statement).update(connection);
            return null;
        });
        return database;
    }

    private static List<String> statementsOf(String script) {
        return Arrays.stream(script.split(";")).map(String::strip).filter(sql -> !sql.isEmpty()).toList();
    }

    private static String read() {
        try (InputStream input = Objects.requireNonNull(SchemaMigration.class.getResourceAsStream(SCRIPT), "Missing " + SCRIPT)) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
