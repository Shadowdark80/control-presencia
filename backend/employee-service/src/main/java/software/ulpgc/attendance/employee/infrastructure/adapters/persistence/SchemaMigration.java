package software.ulpgc.attendance.employee.infrastructure.adapters.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class SchemaMigration {
    private static final List<String> SCRIPTS = List.of("/db/V1__create_employees.sql", "/db/V2__demo_data.sql");

    private SchemaMigration() {
    }

    public static void apply(Database database) {
        List<String> statements = SCRIPTS.stream().map(SchemaMigration::read).flatMap(SchemaMigration::statementsOf).toList();
        database.inTransaction(connection -> {
            try (Statement statement = connection.createStatement()) {
                for (String sql : statements) statement.execute(sql);
            }
            return null;
        });
    }

    private static Stream<String> statementsOf(String script) {
        return Arrays.stream(script.split(";")).map(String::trim).filter(sql -> !sql.isEmpty());
    }

    private static String read(String script) {
        try (InputStream input = Objects.requireNonNull(SchemaMigration.class.getResourceAsStream(script), "Missing " + script)) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
