package software.ulpgc.attendance.clocking.architecture.model;

public enum ClockingOrigin {
    WEB, CLOCKING_TERMINAL, MOBILE, MANUAL;

    public boolean setsItsOwnTime() {
        return this == MANUAL;
    }
}
