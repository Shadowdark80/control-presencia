package software.ulpgc.attendance.clocking.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PresenceTest {
    private static final UUID ANA = UUID.randomUUID();
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 1, 5, 8, 0);

    @Test
    void a_clocking_validates_its_fields() {
        assertEquals("Forgot", clocking(ClockingType.OUT, EIGHT, ClockingOrigin.MANUAL, " Forgot ").note());
        assertEquals(Optional.empty(), clocking(ClockingType.IN, EIGHT, ClockingOrigin.WEB, " ").comment());
        assertThrows(IllegalArgumentException.class, () -> clocking(ClockingType.OUT, EIGHT, ClockingOrigin.MANUAL, null));
        assertThrows(IllegalArgumentException.class, () -> clocking(ClockingType.OUT, EIGHT, ClockingOrigin.MANUAL, "x".repeat(201)));
        assertThrows(NullPointerException.class, () -> clocking(null, EIGHT, ClockingOrigin.WEB, null));
        assertTrue(ClockingOrigin.MANUAL.setsItsOwnTime());
        assertFalse(ClockingOrigin.CLOCKING_TERMINAL.setsItsOwnTime());
    }

    @Test
    void an_employee_is_present_after_a_clock_in() {
        Presence never = Presence.of(ANA, Optional.empty());
        assertFalse(never.isPresent());
        assertEquals(Optional.empty(), never.since());
        Presence in = Presence.of(ANA, Optional.of(clocking(ClockingType.IN, EIGHT, ClockingOrigin.WEB, null)));
        assertTrue(in.isPresent());
        assertEquals(Optional.of(EIGHT), in.since());
        Presence out = Presence.of(ANA, Optional.of(clocking(ClockingType.OUT, EIGHT, ClockingOrigin.WEB, null)));
        assertFalse(out.isPresent());
        assertEquals(Optional.empty(), out.since());
        assertThrows(IllegalArgumentException.class, () -> new Presence(UUID.randomUUID(), in.lastClocking()));
    }

    @Test
    void accepts_a_coherent_sequence() {
        Presence.of(ANA, Optional.empty()).requireAccepts(clocking(ClockingType.IN, EIGHT, ClockingOrigin.WEB, null));
        Presence in = Presence.of(ANA, Optional.of(clocking(ClockingType.IN, EIGHT, ClockingOrigin.WEB, null)));
        in.requireAccepts(clocking(ClockingType.OUT, EIGHT.plusMinutes(1), ClockingOrigin.WEB, null));
    }

    @Test
    void rejects_duplicate_and_incoherent_clockings() {
        Presence in = Presence.of(ANA, Optional.of(clocking(ClockingType.IN, EIGHT, ClockingOrigin.WEB, null)));
        Presence out = Presence.of(ANA, Optional.of(clocking(ClockingType.OUT, EIGHT, ClockingOrigin.WEB, null)));
        assertMessage("Duplicate", () -> in.requireAccepts(clocking(ClockingType.IN, EIGHT.plusMinutes(1), ClockingOrigin.WEB, null)));
        assertMessage("already clocked in", () -> in.requireAccepts(clocking(ClockingType.IN, EIGHT.plusHours(1), ClockingOrigin.WEB, null)));
        assertMessage("without a previous clock-in", () -> Presence.of(ANA, Optional.empty())
                .requireAccepts(clocking(ClockingType.OUT, EIGHT, ClockingOrigin.WEB, null)));
        assertMessage("without a previous clock-in", () -> out.requireAccepts(clocking(ClockingType.OUT, EIGHT.plusHours(1), ClockingOrigin.WEB, null)));
        assertMessage("later than the last one", () -> in.requireAccepts(clocking(ClockingType.OUT, EIGHT.minusHours(1), ClockingOrigin.MANUAL, "Fix")));
        Clocking other = new Clocking(UUID.randomUUID(), UUID.randomUUID(), ClockingType.OUT, EIGHT.plusHours(1), ClockingOrigin.WEB, null, Instant.now());
        assertThrows(IllegalArgumentException.class, () -> in.requireAccepts(other));
    }

    private static void assertMessage(String fragment, Runnable action) {
        IllegalStateException error = assertThrows(IllegalStateException.class, action::run);
        assertTrue(error.getMessage().contains(fragment), error.getMessage());
    }

    private static Clocking clocking(ClockingType type, LocalDateTime at, ClockingOrigin origin, String note) {
        return new Clocking(UUID.randomUUID(), ANA, type, at, origin, note, Instant.parse("2026-01-05T08:00:00Z"));
    }
}
