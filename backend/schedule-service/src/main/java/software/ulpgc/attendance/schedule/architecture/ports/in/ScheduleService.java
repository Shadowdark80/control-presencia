package software.ulpgc.attendance.schedule.architecture.ports.in;

import software.ulpgc.attendance.schedule.architecture.model.Schedule;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;

public interface ScheduleService {
    Schedule create(Function<UUID, Schedule> definition);

    Schedule get(String scheduleId);

    List<Schedule> list();
}
