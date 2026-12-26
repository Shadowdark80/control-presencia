package software.ulpgc.attendance.clocking.infrastructure.adapters.persistence;

import software.ulpgc.attendance.clocking.architecture.model.Clocking;
import software.ulpgc.attendance.clocking.architecture.model.ClockingOrigin;
import software.ulpgc.attendance.clocking.architecture.model.ClockingType;
import software.ulpgc.attendance.clocking.architecture.ports.out.ClockingRepositoryPort;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcClockingRepository implements ClockingRepositoryPort {
    private static final String INSERT = "INSERT INTO clockings (id, employee_id, type, occurred_at, origin, note, recorded_at) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT = "SELECT id, employee_id, type, occurred_at, origin, note, recorded_at FROM clockings c ";
    private static final String CHRONOLOGICAL = " ORDER BY occurred_at, id";

    private final Database database;

    public JdbcClockingRepository(Database database) {
        this.database = database;
        SchemaMigration.apply(database);
    }

    @Override
    public void save(Clocking clocking) {
        database.inTransaction(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
                statement.setObject(1, clocking.id());
                statement.setObject(2, clocking.employeeId());
                statement.setString(3, clocking.type().name());
                statement.setObject(4, clocking.occurredAt());
                statement.setString(5, clocking.origin().name());
                statement.setString(6, clocking.note());
                statement.setObject(7, clocking.recordedAt().atOffset(ZoneOffset.UTC));
                return statement.executeUpdate();
            }
        });
    }

    @Override
    public Optional<Clocking> findById(UUID clockingId) {
        return find("WHERE id = ?", clockingId).stream().findFirst();
    }

    @Override
    public Optional<Clocking> findLast(UUID employeeId) {
        return find("WHERE employee_id = ? ORDER BY occurred_at DESC, id DESC LIMIT 1", employeeId).stream().findFirst();
    }

    @Override
    public List<Clocking> findByEmployee(UUID employeeId, LocalDateTime from, LocalDateTime to) {
        return find("WHERE employee_id = ? AND occurred_at >= ? AND occurred_at < ?" + CHRONOLOGICAL, employeeId, from, to);
    }

    @Override
    public List<Clocking> findBetween(LocalDateTime from, LocalDateTime to) {
        return find("WHERE occurred_at >= ? AND occurred_at < ?" + CHRONOLOGICAL, from, to);
    }

    @Override
    public List<Clocking> findLastOfEachEmployee() {
        return find("WHERE occurred_at = (SELECT MAX(occurred_at) FROM clockings WHERE employee_id = c.employee_id)" + CHRONOLOGICAL);
    }

    private List<Clocking> find(String condition, Object... values) {
        return database.inTransaction(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT + condition)) {
                for (int i = 0; i < values.length; i++) statement.setObject(i + 1, values[i]);
                ResultSet rows = statement.executeQuery();
                List<Clocking> clockings = new ArrayList<>();
                while (rows.next()) clockings.add(toClocking(rows));
                return clockings;
            }
        });
    }

    private static Clocking toClocking(ResultSet row) throws SQLException {
        return new Clocking(row.getObject("id", UUID.class), row.getObject("employee_id", UUID.class),
                ClockingType.valueOf(row.getString("type")), row.getObject("occurred_at", LocalDateTime.class),
                ClockingOrigin.valueOf(row.getString("origin")), row.getString("note"),
                row.getObject("recorded_at", OffsetDateTime.class).toInstant());
    }
}
