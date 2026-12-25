package com.uxplima.motd.paper.adapter.inbound.command;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import com.uxplima.motd.adapter.outbound.PluginSettings;
import com.uxplima.motd.application.MaintenanceSwitch;
import com.uxplima.motd.application.message.Keys;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthLines;
import com.uxplima.uxmlib.health.HealthReport;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

@FromConfig(value = MotdCommand.KEY, fallbackName = "uxmmotd", description = "Manage the MOTD")
public final class MotdCommand {

    public static final String KEY = "uxmmotd";

    private final PluginSettings settings;
    private final MaintenanceSwitch maintenance;
    private final Messages messages;
    private final String version;

    private final Scheduler scheduler;
    private final Supplier<List<HealthCheck>> health;

    public MotdCommand(
            PluginSettings settings,
            MaintenanceSwitch maintenance,
            Messages messages,
            String version,
            Scheduler scheduler,
            Supplier<List<HealthCheck>> health) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.maintenance = Objects.requireNonNull(maintenance, "maintenance");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.version = Objects.requireNonNull(version, "version");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.health = Objects.requireNonNull(health, "health");
    }

    @Subcommand("")
    @Permission("uxmmotd.admin.version")
    public void root(Sender sender) {
        messages.send(sender.bukkit(), Keys.USAGE);
    }

    @FromConfig(value = "reload", fallbackName = "reload", description = "Reload the files")
    @Permission("uxmmotd.admin.reload")
    public void reload(Sender sender) {
        long startedAt = System.nanoTime();
        try {
            settings.reload();
        } catch (RuntimeException reloadFailed) {
            messages.send(sender.bukkit(), Keys.RELOAD_FAILED);
            throw reloadFailed;
        }
        long millis = (System.nanoTime() - startedAt) / 1_000_000L;
        messages.send(sender.bukkit(), Keys.RELOADED, Text.placeholder("ms", String.valueOf(millis)));
    }

    @FromConfig(value = "version", fallbackName = "version", description = "Show the plugin version")
    @Permission("uxmmotd.admin.version")
    public void version(Sender sender) {
        messages.send(sender.bukkit(), Keys.VERSION, Text.placeholder("version", version));
    }

    @FromConfig(value = "maintenance", fallbackName = "maintenance", description = "Show whether maintenance is on")
    @Permission("uxmmotd.admin.maintenance")
    public void maintenance(Sender sender) {
        maintenanceStatus(sender);
    }

    @FromConfig(value = "maintenance-on", fallbackName = "maintenance on", description = "Turn maintenance on")
    @Permission("uxmmotd.admin.maintenance")
    public void maintenanceOn(Sender sender) {
        report(sender, maintenance.turn(true));
    }

    @FromConfig(value = "maintenance-off", fallbackName = "maintenance off", description = "Turn maintenance off")
    @Permission("uxmmotd.admin.maintenance")
    public void maintenanceOff(Sender sender) {
        report(sender, maintenance.turn(false));
    }

    @FromConfig(
            value = "maintenance-status",
            fallbackName = "maintenance status",
            description = "Show whether maintenance is on")
    @Permission("uxmmotd.admin.maintenance")
    public void maintenanceStatus(Sender sender) {
        messages.send(sender.bukkit(), maintenance.isOn() ? Keys.MAINTENANCE_STATUS_ON : Keys.MAINTENANCE_STATUS_OFF);
    }

    private void report(Sender sender, MaintenanceSwitch.Outcome outcome) {
        Keys key =
                switch (outcome) {
                    case MaintenanceSwitch.Outcome.Changed changed ->
                        changed.nowOn() ? Keys.MAINTENANCE_TURNED_ON : Keys.MAINTENANCE_TURNED_OFF;
                    case MaintenanceSwitch.Outcome.Unchanged unchanged ->
                        unchanged.nowOn() ? Keys.MAINTENANCE_ALREADY_ON : Keys.MAINTENANCE_ALREADY_OFF;
                };
        messages.send(sender.bukkit(), key);
    }

    @FromConfig(value = "doctor", fallbackName = "doctor", description = "Check the plugin and list any problem")
    @Permission("uxmmotd.admin.doctor")
    public void doctor(Sender sender) {
        messages.send(sender.bukkit(), Keys.DOCTOR_HEADER);
        scheduler.async(() -> say(sender, HealthReport.run(health.get())));
    }

    private void say(Sender sender, HealthReport report) {
        HealthLines lines = new HealthLines(messages, Keys.DOCTOR_CHECKS);
        for (HealthReport.Entry entry : report.entries()) {
            messages.send(
                    sender.bukkit(),
                    switch (entry.result().status()) {
                        case OK -> Keys.DOCTOR_OK;
                        case WARN -> Keys.DOCTOR_WARN;
                        case FAIL -> Keys.DOCTOR_FAIL;
                    },
                    Text.component("check", lines.name(sender.bukkit(), entry)),
                    Text.component("said", lines.said(sender.bukkit(), entry)));
        }
        messages.send(sender.bukkit(), report.hasFailure() ? Keys.DOCTOR_UNWELL : Keys.DOCTOR_WELL);
    }
}
