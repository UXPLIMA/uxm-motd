package com.uxplima.motd.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import com.uxplima.motd.application.port.MaintenanceStore;
import com.uxplima.motd.domain.MotdEntry;
import com.uxplima.motd.domain.MotdPicker;
import com.uxplima.motd.domain.PlayerCount;
import com.uxplima.motd.domain.PlayerCounts;

public final class ComposePing {

    private final Supplier<Settings> settings;
    private final MotdPicker picker;
    private final MaintenanceStore maintenance;

    public ComposePing(Supplier<Settings> settings, MotdPicker picker, MaintenanceStore maintenance) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.picker = Objects.requireNonNull(picker, "picker");
        this.maintenance = Objects.requireNonNull(maintenance, "maintenance");
    }

    public PingView run(PingRequest request) {
        Objects.requireNonNull(request, "request");
        Settings current = settings.get();
        PlayerCount players = PlayerCounts.shown(
                request.onlinePlayers(), request.maximumPlayers(), current.countMode(), current.countOffset());

        if (maintenance.isEnabled()) {
            Settings.Maintenance closed = current.maintenance();
            return new PingView(
                    linesOf(closed.motd()),
                    players,
                    closed.hoverLines(),
                    textOf(closed.version()),
                    closed.version().enabled() && closed.version().forceMismatch(),
                    closed.motd().hasIcon()
                            ? closed.motd().icon()
                            : current.icons().maintenanceFile());
        }

        MotdEntry entry = picker.pick(current.motds(), current.rotation());
        return new PingView(
                linesOf(entry),
                players,
                current.hoverLines(),
                textOf(current.version()),
                current.version().enabled() && current.version().forceMismatch(),
                iconOf(entry, current));
    }

    private static String iconOf(MotdEntry entry, Settings settings) {
        return entry.hasIcon() ? entry.icon() : settings.icons().normalFile();
    }

    private static List<String> linesOf(MotdEntry entry) {
        return List.of(entry.firstLine(), entry.secondLine());
    }

    private static Optional<String> textOf(Settings.VersionText version) {
        return version.enabled() ? Optional.of(version.text()) : Optional.empty();
    }
}
