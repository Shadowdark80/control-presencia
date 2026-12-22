package software.ulpgc.attendance.schedule.architecture.domain;

import software.ulpgc.attendance.schedule.architecture.model.Schedule;
import software.ulpgc.attendance.schedule.architecture.ports.in.ScheduleService;
import software.ulpgc.attendance.schedule.architecture.ports.out.ScheduleRepositoryPort;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

public class ScheduleUseCase implements ScheduleService {
    private final ScheduleRepositoryPort repository;
    private final Supplier<UUID> idGenerator;

    public ScheduleUseCase(ScheduleRepositoryPort repository, Supplier<UUID> idGenerator) {
        this.repository = repository;
        this.idGenerator = idGenerator;
    }

    @Override
    public Schedule create(Function<UUID, Schedule> definition) {
        Schedule schedule = Objects.requireNonNull(definition, "Schedule definition is required.").apply(idGenerator.get());
        requireFree(schedule.name());
        repository.save(schedule);
        return schedule;
    }

    @Override
    public Schedule get(String scheduleId) {
        UUID id = Ids.parse(scheduleId, "Schedule id");
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Schedule " + scheduleId + " does not exist."));
    }

    @Override
    public List<Schedule> list() {
        return repository.findAll();
    }

    private void requireFree(String name) {
        repository.findByName(name).ifPresent(taken -> {
            throw new IllegalStateException("Schedule name '" + taken.name() + "' is already taken.");
        });
    }
}
