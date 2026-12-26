package software.ulpgc.attendance.clocking.architecture.ports.in;

import software.ulpgc.attendance.clocking.architecture.model.Presence;

import java.util.List;

public interface PresenceService {
    Presence presenceOf(String employeeId);

    List<Presence> present();
}
