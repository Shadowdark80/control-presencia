package software.ulpgc.attendance.schedule.architecture.ports.out;

import software.ulpgc.attendance.schedule.architecture.model.Schedule;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScheduleRepositoryPort {
    void save(Schedule schedule);

    Optional<Schedule> findById(UUID scheduleId);

    Optional<Schedule> findByName(String name);

    List<Schedule> findAll();
}
