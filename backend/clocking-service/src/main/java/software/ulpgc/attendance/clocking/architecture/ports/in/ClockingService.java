package software.ulpgc.attendance.clocking.architecture.ports.in;

import software.ulpgc.attendance.clocking.architecture.model.Clocking;
import software.ulpgc.attendance.clocking.architecture.model.ClockingOrigin;
import software.ulpgc.attendance.clocking.architecture.model.ClockingType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ClockingService {
    Clocking clock(String employeeId, ClockingType type, ClockingOrigin origin, LocalDateTime at, String note);

    Clocking get(String clockingId);

    List<Clocking> listFor(String employeeId, LocalDate from, LocalDate to);

    List<Clocking> listBetween(LocalDate from, LocalDate to);
}
