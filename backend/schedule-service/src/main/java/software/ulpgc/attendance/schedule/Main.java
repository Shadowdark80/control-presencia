package software.ulpgc.attendance.schedule;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.attendance.schedule.architecture.domain.*;
import software.ulpgc.attendance.schedule.architecture.ports.out.*;
import software.ulpgc.attendance.schedule.infrastructure.adapters.employees.HttpEmployeeDirectory;
import software.ulpgc.attendance.schedule.infrastructure.adapters.http.ScheduleHttpServer;
import software.ulpgc.attendance.schedule.infrastructure.adapters.persistence.*;

import java.util.Optional;
import java.util.UUID;

public class Main {

    public static void main(String[] args) {
        Gson gson = new GsonBuilder().disableHtmlEscaping().create();
        Optional<Database> database = env("DB_URL")
                .map(url -> new Database(url, env("DB_USER").orElse(""), env("DB_PASSWORD").orElse("")));
        AssignmentRepositoryPort assignmentRepository = assignmentRepository(database);
        EmployeeDirectoryPort directory = new HttpEmployeeDirectory(env("EMPLOYEE_SERVICE_URL").orElse("http://employee-service:8080"), gson);
        ScheduleUseCase schedules = new ScheduleUseCase(scheduleRepository(database, gson), UUID::randomUUID);
        CalendarUseCase calendars = new CalendarUseCase(calendarRepository(database), UUID::randomUUID);
        AssignmentUseCase assignments = new AssignmentUseCase(assignmentRepository, schedules, calendars, directory, UUID::randomUUID);
        WorkdayUseCase workdays = new WorkdayUseCase(assignmentRepository, schedules, calendars, directory);
        new ScheduleHttpServer(schedules, calendars, assignments, workdays, gson)
                .start(Integer.parseInt(env("PORT").orElse("8080")));
    }

    private static ScheduleRepositoryPort scheduleRepository(Optional<Database> database, Gson gson) {
        return database.<ScheduleRepositoryPort>map(db -> new JdbcScheduleRepository(db, gson)).orElseGet(InMemoryScheduleRepository::new);
    }

    private static CalendarRepositoryPort calendarRepository(Optional<Database> database) {
        return database.<CalendarRepositoryPort>map(JdbcCalendarRepository::new).orElseGet(InMemoryCalendarRepository::new);
    }

    private static AssignmentRepositoryPort assignmentRepository(Optional<Database> database) {
        return database.<AssignmentRepositoryPort>map(JdbcAssignmentRepository::new).orElseGet(InMemoryAssignmentRepository::new);
    }

    private static Optional<String> env(String name) {
        return Optional.ofNullable(System.getenv(name)).filter(value -> !value.isBlank());
    }
}
