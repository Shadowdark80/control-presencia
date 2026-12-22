package software.ulpgc.attendance.schedule.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public sealed interface Schedule permits OfficeSchedule, SplitSchedule, RotatingSchedule, OnCallSchedule {

    UUID id();

    String name();

    Duration tolerance();

    ScheduleType type();

    List<Shift> shiftsOn(LocalDate date);
}
