package com.uxplima.motd.application;

import java.util.Objects;

import com.uxplima.motd.application.port.MaintenanceStore;

public final class MaintenanceSwitch {

    private final MaintenanceStore store;

    public MaintenanceSwitch(MaintenanceStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    public boolean isOn() {
        return store.isEnabled();
    }

    public Outcome turn(boolean on) {
        if (store.isEnabled() == on) {
            return new Outcome.Unchanged(on);
        }
        store.enabled(on);
        return new Outcome.Changed(on);
    }

    public sealed interface Outcome {

        record Changed(boolean nowOn) implements Outcome {}

        record Unchanged(boolean nowOn) implements Outcome {}
    }
}
