package com.uxplima.motd.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.uxplima.motd.application.port.MaintenanceStore;
import com.uxplima.motd.domain.MotdEntry;
import com.uxplima.motd.domain.PlayerCountMode;
import com.uxplima.motd.domain.Rotation;
import org.junit.jupiter.api.Test;

class EvaluateJoinTest {

    private static final UUID LISTED = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID STRANGER = UUID.fromString("00000000-0000-0000-0000-000000000002");

    private final MemoryStore store = new MemoryStore();
    private final EvaluateJoin join = new EvaluateJoin(EvaluateJoinTest::settings, store);

    @Test
    void everyoneJoinsWhileMaintenanceIsOff() {
        assertThat(join.decide(new EvaluateJoin.Joiner(STRANGER, "Steve", false)))
                .isEqualTo(new EvaluateJoin.Decision.Allowed());
    }

    @Test
    void aStrangerIsTurnedAwayDuringMaintenance() {
        store.enabled(true);

        assertThat(join.decide(new EvaluateJoin.Joiner(STRANGER, "Steve", false)))
                .isEqualTo(new EvaluateJoin.Decision.Rejected());
    }

    @Test
    void theBypassPermissionLetsAPlayerIn() {
        store.enabled(true);

        assertThat(join.decide(new EvaluateJoin.Joiner(STRANGER, "Steve", true)))
                .isEqualTo(new EvaluateJoin.Decision.Allowed());
    }

    @Test
    void aListedIdLetsAPlayerIn() {
        store.enabled(true);

        assertThat(join.decide(new EvaluateJoin.Joiner(LISTED, "Steve", false)))
                .isEqualTo(new EvaluateJoin.Decision.Allowed());
    }

    @Test
    void aListedNameMatchesWithoutCase() {
        store.enabled(true);

        assertThat(join.decide(new EvaluateJoin.Joiner(STRANGER, "notch", false)))
                .isEqualTo(new EvaluateJoin.Decision.Allowed());
    }

    @Test
    void theSwitchReportsWhetherItChangedAnything() {
        MaintenanceSwitch toggle = new MaintenanceSwitch(store);

        assertThat(toggle.turn(false)).isEqualTo(new MaintenanceSwitch.Outcome.Unchanged(false));
        assertThat(toggle.turn(true)).isEqualTo(new MaintenanceSwitch.Outcome.Changed(true));
        assertThat(toggle.isOn()).isTrue();
        assertThat(toggle.turn(true)).isEqualTo(new MaintenanceSwitch.Outcome.Unchanged(true));
        assertThat(store.isEnabled()).isTrue();
    }

    private static Settings settings() {
        Settings.VersionText version = new Settings.VersionText(false, "", false);
        return new Settings(
                "en",
                List.of(new MotdEntry("hello", "world")),
                new Rotation.InOrder(),
                new PlayerCountMode.Real(),
                0,
                List.of(),
                version,
                270,
                new Settings.Icons("icon.png", "maintenance.png"),
                new Settings.Maintenance(
                        new MotdEntry("closed", ""), List.of(), version, Set.of("Notch"), Set.of(LISTED)));
    }

    private static final class MemoryStore implements MaintenanceStore {
        private boolean enabled;

        @Override
        public boolean isEnabled() {
            return enabled;
        }

        @Override
        public void enabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
