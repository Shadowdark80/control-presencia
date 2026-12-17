package software.ulpgc.attendance.employee.infrastructure.adapters.persistence;

import software.ulpgc.attendance.employee.architecture.model.Team;
import software.ulpgc.attendance.employee.architecture.ports.out.TeamRepositoryPort;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class JdbcTeamRepository implements TeamRepositoryPort {
    private static final String INSERT = "INSERT INTO teams (id, name, name_lower, created_at) VALUES (?, ?, ?, ?)";
    private static final String EXISTS = "SELECT 1 FROM teams WHERE id = ?";
    private static final String DELETE_MEMBERS = "DELETE FROM team_members WHERE team_id = ?";
    private static final String INSERT_MEMBER = "INSERT INTO team_members (team_id, employee_id) VALUES (?, ?)";
    private static final String SELECT = "SELECT id, name, created_at FROM teams ";
    private static final String SELECT_MEMBERS = "SELECT employee_id FROM team_members WHERE team_id = ?";

    private record TeamRow(UUID id, String name, Instant createdAt) {
    }

    private final Database database;

    public JdbcTeamRepository(Database database) {
        this.database = database;
        SchemaMigration.apply(database);
    }

    @Override
    public void save(Team team) {
        database.inTransaction(connection -> {
            if (!exists(connection, team.id())) insert(connection, team);
            replaceMembers(connection, team);
            return null;
        });
    }

    @Override
    public Optional<Team> findById(UUID teamId) {
        return find("WHERE id = ?", teamId).stream().findFirst();
    }

    @Override
    public Optional<Team> findByName(String name) {
        return find("WHERE name_lower = ?", Team.normalize(name)).stream().findFirst();
    }

    @Override
    public List<Team> findAll() {
        return find("ORDER BY name_lower", null);
    }

    @Override
    public List<Team> findByMember(UUID employeeId) {
        return find("WHERE id IN (SELECT team_id FROM team_members WHERE employee_id = ?) ORDER BY name_lower", employeeId);
    }

    private boolean exists(Connection connection, UUID teamId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(EXISTS)) {
            statement.setObject(1, teamId);
            return statement.executeQuery().next();
        }
    }

    private void insert(Connection connection, Team team) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setObject(1, team.id());
            statement.setString(2, team.name());
            statement.setString(3, team.normalizedName());
            statement.setObject(4, team.createdAt().atOffset(ZoneOffset.UTC));
            statement.executeUpdate();
        }
    }

    private void replaceMembers(Connection connection, Team team) throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement(DELETE_MEMBERS);
             PreparedStatement insert = connection.prepareStatement(INSERT_MEMBER)) {
            delete.setObject(1, team.id());
            delete.executeUpdate();
            for (UUID member : team.members()) {
                insert.setObject(1, team.id());
                insert.setObject(2, member);
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    private List<Team> find(String condition, Object value) {
        return database.inTransaction(connection -> {
            List<TeamRow> rows = readRows(connection, condition, value);
            List<Team> teams = new ArrayList<>();
            for (TeamRow row : rows) teams.add(new Team(row.id(), row.name(), membersOf(connection, row.id()), row.createdAt()));
            return teams;
        });
    }

    private List<TeamRow> readRows(Connection connection, String condition, Object value) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + condition)) {
            if (value != null) statement.setObject(1, value);
            ResultSet rows = statement.executeQuery();
            List<TeamRow> result = new ArrayList<>();
            while (rows.next())
                result.add(new TeamRow(rows.getObject("id", UUID.class), rows.getString("name"),
                        rows.getObject("created_at", OffsetDateTime.class).toInstant()));
            return result;
        }
    }

    private Set<UUID> membersOf(Connection connection, UUID teamId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_MEMBERS)) {
            statement.setObject(1, teamId);
            ResultSet rows = statement.executeQuery();
            Set<UUID> members = new HashSet<>();
            while (rows.next()) members.add(rows.getObject("employee_id", UUID.class));
            return members;
        }
    }
}
