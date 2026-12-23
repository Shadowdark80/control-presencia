package software.ulpgc.attendance.schedule.infrastructure.adapters.persistence;

import software.ulpgc.attendance.schedule.architecture.model.Holiday;
import software.ulpgc.attendance.schedule.architecture.model.WorkCalendar;
import software.ulpgc.attendance.schedule.architecture.ports.out.CalendarRepositoryPort;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class JdbcCalendarRepository implements CalendarRepositoryPort {
    private static final String INSERT = "INSERT INTO calendars (id, name, name_lower) VALUES (?, ?, ?)";
    private static final String EXISTS = "SELECT 1 FROM calendars WHERE id = ?";
    private static final String DELETE_HOLIDAYS = "DELETE FROM holidays WHERE calendar_id = ?";
    private static final String INSERT_HOLIDAY = "INSERT INTO holidays (calendar_id, holiday_date, description) VALUES (?, ?, ?)";
    private static final String SELECT = "SELECT id, name FROM calendars ";
    private static final String SELECT_HOLIDAYS = "SELECT holiday_date, description FROM holidays WHERE calendar_id = ?";

    private record CalendarRow(UUID id, String name) {
    }

    private final Database database;

    public JdbcCalendarRepository(Database database) {
        this.database = database;
        SchemaMigration.apply(database);
    }

    @Override
    public void save(WorkCalendar calendar) {
        database.inTransaction(connection -> {
            if (!exists(connection, calendar.id())) insert(connection, calendar);
            replaceHolidays(connection, calendar);
            return null;
        });
    }

    @Override
    public Optional<WorkCalendar> findById(UUID calendarId) {
        return find("WHERE id = ?", calendarId).stream().findFirst();
    }

    @Override
    public Optional<WorkCalendar> findByName(String name) {
        return find("WHERE name_lower = ?", WorkCalendar.normalize(name)).stream().findFirst();
    }

    @Override
    public List<WorkCalendar> findAll() {
        return find("ORDER BY name_lower", null);
    }

    private boolean exists(Connection connection, UUID calendarId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(EXISTS)) {
            statement.setObject(1, calendarId);
            return statement.executeQuery().next();
        }
    }

    private void insert(Connection connection, WorkCalendar calendar) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setObject(1, calendar.id());
            statement.setString(2, calendar.name());
            statement.setString(3, calendar.normalizedName());
            statement.executeUpdate();
        }
    }

    private void replaceHolidays(Connection connection, WorkCalendar calendar) throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement(DELETE_HOLIDAYS);
             PreparedStatement insert = connection.prepareStatement(INSERT_HOLIDAY)) {
            delete.setObject(1, calendar.id());
            delete.executeUpdate();
            for (Holiday holiday : calendar.holidays()) {
                insert.setObject(1, calendar.id());
                insert.setObject(2, holiday.date());
                insert.setString(3, holiday.description());
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    private List<WorkCalendar> find(String condition, Object value) {
        return database.inTransaction(connection -> {
            List<CalendarRow> rows = readRows(connection, condition, value);
            List<WorkCalendar> calendars = new ArrayList<>();
            for (CalendarRow row : rows) calendars.add(new WorkCalendar(row.id(), row.name(), holidaysOf(connection, row.id())));
            return calendars;
        });
    }

    private List<CalendarRow> readRows(Connection connection, String condition, Object value) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + condition)) {
            if (value != null) statement.setObject(1, value);
            ResultSet rows = statement.executeQuery();
            List<CalendarRow> result = new ArrayList<>();
            while (rows.next()) result.add(new CalendarRow(rows.getObject("id", UUID.class), rows.getString("name")));
            return result;
        }
    }

    private Set<Holiday> holidaysOf(Connection connection, UUID calendarId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_HOLIDAYS)) {
            statement.setObject(1, calendarId);
            ResultSet rows = statement.executeQuery();
            Set<Holiday> holidays = new HashSet<>();
            while (rows.next())
                holidays.add(new Holiday(rows.getObject("holiday_date", LocalDate.class), rows.getString("description")));
            return holidays;
        }
    }
}
