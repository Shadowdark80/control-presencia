package software.ulpgc.attendance.schedule.infrastructure.adapters.persistence;

import com.google.gson.Gson;
import software.ulpgc.attendance.schedule.architecture.dtos.ScheduleDto;
import software.ulpgc.attendance.schedule.architecture.model.Schedule;
import software.ulpgc.attendance.schedule.architecture.model.ScheduleRules;
import software.ulpgc.attendance.schedule.architecture.ports.out.ScheduleRepositoryPort;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcScheduleRepository implements ScheduleRepositoryPort {
    private static final String INSERT = "INSERT INTO schedules (id, name, name_lower, type, definition) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT = "SELECT id, definition FROM schedules ";

    private final Database database;
    private final Gson gson;

    public JdbcScheduleRepository(Database database, Gson gson) {
        this.database = database;
        this.gson = gson;
        SchemaMigration.apply(database);
    }

    @Override
    public void save(Schedule schedule) {
        database.inTransaction(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
                statement.setObject(1, schedule.id());
                statement.setString(2, schedule.name());
                statement.setString(3, ScheduleRules.normalize(schedule.name()));
                statement.setString(4, schedule.type().name());
                statement.setString(5, gson.toJson(ScheduleDto.from(schedule)));
                return statement.executeUpdate();
            }
        });
    }

    @Override
    public Optional<Schedule> findById(UUID scheduleId) {
        return find("WHERE id = ?", scheduleId).stream().findFirst();
    }

    @Override
    public Optional<Schedule> findByName(String name) {
        return find("WHERE name_lower = ?", ScheduleRules.normalize(name)).stream().findFirst();
    }

    @Override
    public List<Schedule> findAll() {
        return find("ORDER BY name_lower", null);
    }

    private List<Schedule> find(String condition, Object value) {
        return database.inTransaction(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT + condition)) {
                if (value != null) statement.setObject(1, value);
                ResultSet rows = statement.executeQuery();
                List<Schedule> schedules = new ArrayList<>();
                while (rows.next())
                    schedules.add(gson.fromJson(rows.getString("definition"), ScheduleDto.class)
                            .toSchedule(rows.getObject("id", UUID.class)));
                return schedules;
            }
        });
    }
}
