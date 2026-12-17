package software.ulpgc.attendance.employee.infrastructure.adapters.persistence;

import software.ulpgc.attendance.employee.architecture.model.Employee;
import software.ulpgc.attendance.employee.architecture.ports.out.EmployeeRepositoryPort;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcEmployeeRepository implements EmployeeRepositoryPort {
    private static final String INSERT =
            "INSERT INTO employees (id, code, code_upper, full_name, active, created_at) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE employees SET full_name = ?, active = ? WHERE id = ?";
    private static final String SELECT = "SELECT id, code, full_name, active, created_at FROM employees ";

    private final Database database;

    public JdbcEmployeeRepository(Database database) {
        this.database = database;
        SchemaMigration.apply(database);
    }

    @Override
    public void save(Employee employee) {
        database.inTransaction(connection -> update(connection, employee) > 0 ? 1 : insert(connection, employee));
    }

    @Override
    public Optional<Employee> findById(UUID employeeId) {
        return findAll("WHERE id = ?", employeeId).stream().findFirst();
    }

    @Override
    public Optional<Employee> findByCode(String code) {
        return findAll("WHERE code_upper = ?", Employee.normalize(code)).stream().findFirst();
    }

    @Override
    public List<Employee> findAll() {
        return findAll("ORDER BY code_upper", null);
    }

    private int update(Connection connection, Employee employee) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE)) {
            statement.setString(1, employee.fullName());
            statement.setBoolean(2, employee.active());
            statement.setObject(3, employee.id());
            return statement.executeUpdate();
        }
    }

    private int insert(Connection connection, Employee employee) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setObject(1, employee.id());
            statement.setString(2, employee.code());
            statement.setString(3, employee.normalizedCode());
            statement.setString(4, employee.fullName());
            statement.setBoolean(5, employee.active());
            statement.setObject(6, employee.createdAt().atOffset(ZoneOffset.UTC));
            return statement.executeUpdate();
        }
    }

    private List<Employee> findAll(String condition, Object value) {
        return database.inTransaction(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT + condition)) {
                if (value != null) statement.setObject(1, value);
                ResultSet rows = statement.executeQuery();
                List<Employee> employees = new ArrayList<>();
                while (rows.next()) employees.add(toEmployee(rows));
                return employees;
            }
        });
    }

    private Employee toEmployee(ResultSet row) throws SQLException {
        return new Employee(row.getObject("id", UUID.class), row.getString("code"), row.getString("full_name"),
                row.getBoolean("active"), row.getObject("created_at", OffsetDateTime.class).toInstant());
    }
}
