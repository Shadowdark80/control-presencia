package software.ulpgc.attendance.schedule.infrastructure.adapters.persistence;

import software.ulpgc.attendance.schedule.architecture.model.AssigneeType;
import software.ulpgc.attendance.schedule.architecture.model.Assignment;
import software.ulpgc.attendance.schedule.architecture.ports.out.AssignmentRepositoryPort;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcAssignmentRepository implements AssignmentRepositoryPort {
    private static final String INSERT = "INSERT INTO assignments "
            + "(id, assignee_type, assignee_id, schedule_id, valid_from, valid_to, calendar_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_END = "UPDATE assignments SET valid_to = ? WHERE id = ?";
    private static final String SELECT = "SELECT id, assignee_type, assignee_id, schedule_id, valid_from, valid_to, calendar_id "
            + "FROM assignments ";

    private final Database database;

    public JdbcAssignmentRepository(Database database) {
        this.database = database;
        SchemaMigration.apply(database);
    }

    @Override
    public void save(Assignment assignment) {
        database.inTransaction(connection -> updateEnd(connection, assignment) == 0 ? insert(connection, assignment) : 1);
    }

    @Override
    public Optional<Assignment> findById(UUID assignmentId) {
        return find("WHERE id = ?", assignmentId).stream().findFirst();
    }

    @Override
    public List<Assignment> findAll() {
        return find("ORDER BY valid_from, id", null);
    }

    @Override
    public List<Assignment> findByAssignee(UUID assigneeId) {
        return find("WHERE assignee_id = ? ORDER BY valid_from, id", assigneeId);
    }

    private int updateEnd(Connection connection, Assignment assignment) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_END)) {
            statement.setObject(1, assignment.validTo());
            statement.setObject(2, assignment.id());
            return statement.executeUpdate();
        }
    }

    private int insert(Connection connection, Assignment assignment) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setObject(1, assignment.id());
            statement.setString(2, assignment.assigneeType().name());
            statement.setObject(3, assignment.assigneeId());
            statement.setObject(4, assignment.scheduleId());
            statement.setObject(5, assignment.validFrom());
            statement.setObject(6, assignment.validTo());
            statement.setObject(7, assignment.calendarId());
            return statement.executeUpdate();
        }
    }

    private List<Assignment> find(String condition, Object value) {
        return database.inTransaction(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT + condition)) {
                if (value != null) statement.setObject(1, value);
                ResultSet rows = statement.executeQuery();
                List<Assignment> assignments = new ArrayList<>();
                while (rows.next()) assignments.add(toAssignment(rows));
                return assignments;
            }
        });
    }

    private static Assignment toAssignment(ResultSet row) throws SQLException {
        return new Assignment(row.getObject("id", UUID.class), AssigneeType.valueOf(row.getString("assignee_type")),
                row.getObject("assignee_id", UUID.class), row.getObject("schedule_id", UUID.class),
                row.getObject("valid_from", LocalDate.class), row.getObject("valid_to", LocalDate.class),
                row.getObject("calendar_id", UUID.class));
    }
}
