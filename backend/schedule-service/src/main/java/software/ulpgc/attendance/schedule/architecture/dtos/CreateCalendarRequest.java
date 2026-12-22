package software.ulpgc.attendance.schedule.architecture.dtos;

public record CreateCalendarRequest(String name) {

    public String requiredName() {
        return Required.value(name, "name");
    }
}
