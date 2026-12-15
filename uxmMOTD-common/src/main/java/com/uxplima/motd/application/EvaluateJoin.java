package com.uxplima.motd.application;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

import com.uxplima.motd.application.port.MaintenanceStore;

public final class EvaluateJoin {

    private final Supplier<Settings> settings;
    private final MaintenanceStore maintenance;

    public EvaluateJoin(Supplier<Settings> settings, MaintenanceStore maintenance) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.maintenance = Objects.requireNonNull(maintenance, "maintenance");
    }

    public Decision decide(Joiner joiner) {
        Objects.requireNonNull(joiner, "joiner");
        if (!maintenance.isEnabled()) {
            return new Decision.Allowed();
        }
        Settings.Maintenance closed = settings.get().maintenance();
        boolean exempt = joiner.hasBypassPermission()
                || closed.exemptIds().contains(joiner.id())
                || closed.exemptNames().stream().anyMatch(name -> name.equalsIgnoreCase(joiner.name()));
        return exempt ? new Decision.Allowed() : new Decision.Rejected();
    }

    public record Joiner(UUID id, String name, boolean hasBypassPermission) {
        public Joiner {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(name, "name");
        }
    }

    public sealed interface Decision {

        record Allowed() implements Decision {}

        record Rejected() implements Decision {}
    }
}
