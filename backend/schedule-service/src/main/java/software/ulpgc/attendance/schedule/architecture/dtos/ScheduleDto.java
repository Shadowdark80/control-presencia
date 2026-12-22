package software.ulpgc.attendance.schedule.architecture.dtos;

import software.ulpgc.attendance.schedule.architecture.model.OfficeSchedule;
import software.ulpgc.attendance.schedule.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.schedule.architecture.model.RotatingSchedule;
import software.ulpgc.attendance.schedule.architecture.model.Schedule;
import software.ulpgc.attendance.schedule.architecture.model.ScheduleType;
import software.ulpgc.attendance.schedule.architecture.model.SplitSchedule;
import software.ulpgc.attendance.schedule.architecture.model.TimeSlot;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public record ScheduleDto(String id, String type, String name, Integer toleranceMinutes, List<String> workDays,
                          List<TimeSlotDto> slots, String cycleStart, List<RotationDayDto> cycle, String firstDuty,
                          String startTime, Integer durationMinutes, Integer everyDays) {

    private static final Map<ScheduleType, BiFunction<ScheduleDto, UUID, Schedule>> BUILDERS = Map.of(
            ScheduleType.OFFICE, ScheduleDto::toOffice,
            ScheduleType.SPLIT, ScheduleDto::toSplit,
            ScheduleType.ROTATING, ScheduleDto::toRotating,
            ScheduleType.ON_CALL, ScheduleDto::toOnCall);

    public static ScheduleDto from(Schedule schedule) {
        return switch (schedule) {
            case OfficeSchedule office -> base(office).withDays(office.workDays(), List.of(office.slot()));
            case SplitSchedule split -> base(split).withDays(split.workDays(), List.of(split.firstSlot(), split.secondSlot()));
            case RotatingSchedule rotating -> new ScheduleDto(rotating.id().toString(), rotating.type().name(), rotating.name(),
                    minutes(rotating.tolerance()), null, null, rotating.cycleStart().toString(),
                    rotating.cycle().stream().map(RotationDayDto::from).toList(), null, null, null, null);
            case OnCallSchedule onCall -> new ScheduleDto(onCall.id().toString(), onCall.type().name(), onCall.name(),
                    minutes(onCall.tolerance()), null, null, null, null, onCall.firstDuty().toString(),
                    onCall.startTime().toString(), minutes(onCall.length()), onCall.everyDays());
        };
    }

    public static List<ScheduleDto> from(List<Schedule> schedules) {
        return schedules.stream().map(ScheduleDto::from).toList();
    }

    public Schedule toSchedule(UUID scheduleId) {
        ScheduleType scheduleType = ScheduleType.valueOf(Required.value(type, "type").toUpperCase(Locale.ROOT));
        return BUILDERS.get(scheduleType).apply(this, scheduleId);
    }

    private Schedule toOffice(UUID scheduleId) {
        List<TimeSlot> timeSlots = timeSlots(1);
        return new OfficeSchedule(scheduleId, name, timeSlots.getFirst(), days(), tolerance());
    }

    private Schedule toSplit(UUID scheduleId) {
        List<TimeSlot> timeSlots = timeSlots(2);
        return new SplitSchedule(scheduleId, name, timeSlots.getFirst(), timeSlots.getLast(), days(), tolerance());
    }

    private Schedule toRotating(UUID scheduleId) {
        return new RotatingSchedule(scheduleId, name, LocalDate.parse(Required.value(cycleStart, "cycleStart")),
                Required.value(cycle, "cycle").stream().map(RotationDayDto::toRotationDay).toList(), tolerance());
    }

    private Schedule toOnCall(UUID scheduleId) {
        return new OnCallSchedule(scheduleId, name, LocalDate.parse(Required.value(firstDuty, "firstDuty")),
                LocalTime.parse(Required.value(startTime, "startTime")),
                Duration.ofMinutes(Required.value(durationMinutes, "durationMinutes")),
                Required.value(everyDays, "everyDays"), tolerance());
    }

    private List<TimeSlot> timeSlots(int expected) {
        List<TimeSlotDto> given = Required.value(slots, "slots");
        if (given.size() != expected)
            throw new IllegalArgumentException("A " + type.toUpperCase(Locale.ROOT) + " schedule needs exactly " + expected + " slot(s).");
        return given.stream().map(TimeSlotDto::toTimeSlot).toList();
    }

    private Set<DayOfWeek> days() {
        return Required.value(workDays, "workDays").stream()
                .map(day -> DayOfWeek.valueOf(day.toUpperCase(Locale.ROOT)))
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(DayOfWeek.class)));
    }

    private Duration tolerance() {
        return Duration.ofMinutes(toleranceMinutes == null ? 0 : toleranceMinutes);
    }

    private static ScheduleDto base(Schedule schedule) {
        return new ScheduleDto(schedule.id().toString(), schedule.type().name(), schedule.name(),
                minutes(schedule.tolerance()), null, null, null, null, null, null, null, null);
    }

    private ScheduleDto withDays(Set<DayOfWeek> days, List<TimeSlot> timeSlots) {
        List<String> sortedDays = days.stream().sorted().map(DayOfWeek::name).toList();
        return new ScheduleDto(id, type, name, toleranceMinutes, sortedDays, timeSlots.stream().map(TimeSlotDto::from).toList(),
                null, null, null, null, null, null);
    }

    private static int minutes(Duration duration) {
        return (int) duration.toMinutes();
    }
}
