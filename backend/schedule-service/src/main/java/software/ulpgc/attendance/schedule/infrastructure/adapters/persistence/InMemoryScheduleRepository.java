package software.ulpgc.attendance.schedule.infrastructure.adapters.persistence;

import software.ulpgc.attendance.schedule.architecture.model.Schedule;
import software.ulpgc.attendance.schedule.architecture.model.ScheduleRules;
import software.ulpgc.attendance.schedule.architecture.ports.out.ScheduleRepositoryPort;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryScheduleRepository implements ScheduleRepositoryPort {
    private final Map<UUID, Schedule> schedules = new ConcurrentHashMap<>();

    @Override
    public void save(Schedule schedule) {
        schedules.put(schedule.id(), schedule);
    }

    @Override
    public Optional<Schedule> findById(UUID scheduleId) {
        return Optional.ofNullable(schedules.get(scheduleId));
    }

    @Override
    public Optional<Schedule> findByName(String name) {
        return schedules.values().stream()
                .filter(schedule -> ScheduleRules.normalize(schedule.name()).equals(ScheduleRules.normalize(name)))
                .findFirst();
    }

    @Override
    public List<Schedule> findAll() {
        return schedules.values().stream().sorted(Comparator.comparing(schedule -> ScheduleRules.normalize(schedule.name()))).toList();
    }
}
