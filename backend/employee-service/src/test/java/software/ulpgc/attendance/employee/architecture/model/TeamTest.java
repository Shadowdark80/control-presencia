package software.ulpgc.attendance.employee.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TeamTest {
    private static final Instant NOW = Instant.parse("2026-12-13T16:00:00Z");
    private final UUID ana = UUID.randomUUID();

    @Test
    void members_are_added_and_removed_without_mutating_the_team() {
        Team team = Team.createNewTeam(UUID.randomUUID(), " Oficina ", NOW);
        Team withAna = team.withMember(ana);
        assertEquals("Oficina", team.name());
        assertFalse(team.teamHasMember(ana));
        assertTrue(withAna.teamHasMember(ana));
        assertFalse(withAna.withoutMember(ana).teamHasMember(ana));
    }

    @Test
    void removing_someone_who_is_not_a_member_fails() {
        Team team = Team.createNewTeam(UUID.randomUUID(), "Oficina", NOW);
        assertThrows(NoSuchElementException.class, () -> team.withoutMember(ana));
    }

    @Test
    void members_cannot_be_changed_from_outside() {
        Set<UUID> members = new HashSet<>(Set.of(ana));
        Team team = new Team(UUID.randomUUID(), "Oficina", members, NOW);
        members.clear();
        assertTrue(team.teamHasMember(ana));
        assertThrows(UnsupportedOperationException.class, () -> team.members().clear());
    }

    @Test
    void names_are_compared_ignoring_case_and_spaces() {
        assertEquals(Team.normalize("oficina"), Team.createNewTeam(UUID.randomUUID(), " OFICINA ", NOW).normalizedName());
    }

    @Test
    void rejects_incomplete_or_malformed_data() {
        assertThrows(NullPointerException.class, () -> Team.createNewTeam(UUID.randomUUID(), null, NOW));
        assertThrows(NullPointerException.class, () -> new Team(UUID.randomUUID(), "Oficina", null, NOW));
        assertThrows(IllegalArgumentException.class, () -> Team.createNewTeam(UUID.randomUUID(), " ", NOW));
        assertThrows(IllegalArgumentException.class, () -> Team.createNewTeam(UUID.randomUUID(), "x".repeat(61), NOW));
        assertThrows(NullPointerException.class, () -> Team.createNewTeam(UUID.randomUUID(), "Oficina", NOW).withMember(null));
    }
}
