package software.ulpgc.attendance.schedule.architecture.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record Assignment(UUID id, AssigneeType assigneeType, UUID assigneeId, UUID scheduleId, LocalDate validFrom,
                         LocalDate validTo, UUID calendarId) {

    public Assignment {
        Objects.requireNonNull(id, "Assignment id is required.");
        Objects.requireNonNull(assigneeType, "assigneeType is required.");
        Objects.requireNonNull(assigneeId, "assigneeId is required.");
        Objects.requireNonNull(scheduleId, "scheduleId is required.");
        Objects.requireNonNull(validFrom, "validFrom is required.");
        if (validTo != null && validTo.isBefore(validFrom))
            throw new IllegalArgumentException("The assignment ends (" + validTo + ") before it starts (" + validFrom + ").");
    }

    public Optional<LocalDate> end() {
        return Optional.ofNullable(validTo);
    }

    public Optional<UUID> calendar() {
        return Optional.ofNullable(calendarId);
    }

    public boolean covers(LocalDate date) {
        return !date.isBefore(validFrom) && (validTo == null || !date.isAfter(validTo));
    }

    public boolean overlaps(Assignment other) {
        boolean sameAssignee = assigneeType == other.assigneeType && assigneeId.equals(other.assigneeId);
        boolean startsBeforeOtherEnds = other.validTo == null || !validFrom.isAfter(other.validTo);
        boolean otherStartsBeforeThisEnds = validTo == null || !other.validFrom.isAfter(validTo);
        return sameAssignee && startsBeforeOtherEnds && otherStartsBeforeThisEnds;
    }

    public Assignment endOn(LocalDate lastDay) {
        Objects.requireNonNull(lastDay, "lastDay is required.");
        if (validTo != null && lastDay.isAfter(validTo))
            throw new IllegalStateException("The assignment already ends on " + validTo + "; it cannot be extended.");
        return new Assignment(id, assigneeType, assigneeId, scheduleId, validFrom, lastDay, calendarId);
    }

    public boolean isDirect() {
        return assigneeType == AssigneeType.EMPLOYEE;
    }
}
