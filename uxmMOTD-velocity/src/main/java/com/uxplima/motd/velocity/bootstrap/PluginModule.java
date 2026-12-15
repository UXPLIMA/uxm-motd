package com.uxplima.motd.velocity.bootstrap;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;

import com.uxplima.motd.adapter.outbound.AudienceLocales;
import com.uxplima.motd.adapter.outbound.CommandDefinitions;
import com.uxplima.motd.adapter.outbound.FileMaintenanceStore;
import com.uxplima.motd.adapter.outbound.MessageCatalogs;
import com.uxplima.motd.adapter.outbound.PluginHealth;
import com.uxplima.motd.adapter.outbound.PluginSettings;
import com.uxplima.motd.adapter.outbound.ShippedIcons;
import com.uxplima.motd.adapter.outbound.render.ComponentWidth;
import com.uxplima.motd.adapter.outbound.render.MotdRenderer;
import com.uxplima.motd.adapter.outbound.style.Themes;
import com.uxplima.motd.application.ComposePing;
import com.uxplima.motd.application.EvaluateJoin;
import com.uxplima.motd.application.MaintenanceSwitch;
import com.uxplima.motd.application.Settings;
import com.uxplima.motd.application.port.MaintenanceStore;
import com.uxplima.motd.domain.MotdPicker;
import com.uxplima.motd.domain.font.GlyphAdvances;
import com.uxplima.motd.domain.font.TextWidth;
import com.uxplima.motd.velocity.adapter.inbound.command.MotdCommand;
import com.uxplima.motd.velocity.adapter.inbound.listener.LoginListener;
import com.uxplima.motd.velocity.adapter.inbound.listener.ProxyPingListener;
import com.uxplima.motd.velocity.adapter.outbound.VelocityIcons;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.velocitypowered.api.event.command.PlayerAvailableCommandsEvent;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.proxy.ProxyPingEvent;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

final class PluginModule {

    private final Object plugin;
    private final ProxyServer proxy;
    private final Path dataDirectory;
    private final Logger logger;
    private final Consumer<String> warnings;

    PluginModule(Object plugin, ProxyServer proxy, Logger logger, Path dataDirectory) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.proxy = Objects.requireNonNull(proxy, "proxy");
        this.dataDirectory = Objects.requireNonNull(dataDirectory, "dataDirectory");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.warnings = logger::warn;
    }

    private void mergeShippedConfig(Path folder) {
        Path file = folder.resolve("config.conf");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            if (PluginSettings.bringUpToDate(file, getClass().getClassLoader())) {
                logger.info("config.conf has the keys this release adds. Nothing you wrote changed, and the"
                        + " file as it was is in backups/.");
            }
        } catch (RuntimeException unreadable) {
            warnings.accept("config.conf could not be brought up to date: " + unreadable.getMessage());
        }
    }

    void wire() {
        mergeShippedConfig(dataDirectory);
        ShippedIcons.extractIfAbsent(dataDirectory, getClass().getClassLoader(), ShippedIcons.SHIPPED, warnings);
        Styler styler = Themes.loadOrExtract(
                dataDirectory.resolve("theme.conf"), getClass().getClassLoader(), warnings);
        PluginSettings settings = PluginSettings.loadOrExtract(
                dataDirectory.resolve("config.conf"), getClass().getClassLoader(), styler, warnings);
        Settings snapshot = settings.current();

        Messages messages = MessageCatalogs.load(
                dataDirectory.resolve("messages"),
                getClass().getClassLoader(),
                styler,
                AudienceLocales.of(snapshot),
                warnings);

        settings.onReload(current -> {
            styler.reload(Themes.themeOf(
                    dataDirectory.resolve("theme.conf"), getClass().getClassLoader(), warnings));
            MessageCatalogs.reload(
                    messages,
                    dataDirectory.resolve("messages"),
                    getClass().getClassLoader(),
                    styler,
                    AudienceLocales.of(current),
                    warnings);
        });

        MaintenanceStore maintenanceStore = FileMaintenanceStore.at(dataDirectory.resolve("maintenance.conf"));
        MaintenanceSwitch maintenance = new MaintenanceSwitch(maintenanceStore);

        MotdRenderer renderer = new MotdRenderer(new ComponentWidth(new TextWidth(GlyphAdvances.defaultFont())));
        ComposePing composePing =
                new ComposePing(settings::current, new MotdPicker(RandomGenerator.getDefault()), maintenanceStore);

        VelocityIcons icons = new VelocityIcons(warnings);
        icons.load(dataDirectory, snapshot.icons().normalFile(), snapshot.iconFiles());
        settings.onReload(current -> icons.load(dataDirectory, current.icons().normalFile(), current.iconFiles()));

        proxy.getEventManager()
                .register(
                        plugin,
                        ProxyPingEvent.class,
                        new ProxyPingListener(composePing, renderer, settings::current, icons));
        proxy.getEventManager()
                .register(
                        plugin,
                        LoginEvent.class,
                        new LoginListener(new EvaluateJoin(settings::current, maintenanceStore), messages));

        MotdCommand command = new MotdCommand(
                settings,
                maintenance,
                messages,
                versionOf(),
                () -> java.util.List.of(
                        PluginHealth.content(() -> settings.current().motds().size()),
                        PluginHealth.icons(icons::named, icons::read)),
                task -> proxy.getScheduler().buildTask(plugin, task).schedule());
        CommandDefinitions definitions = CommandDefinitions.loadOrExtract(
                dataDirectory.resolve("commands.conf"), getClass().getClassLoader());
        command.register(proxy.getCommandManager(), definitions);
        proxy.getEventManager()
                .register(plugin, PlayerAvailableCommandsEvent.class, command.localizedWords(definitions));
    }

    private String versionOf() {
        return proxy.getPluginManager()
                .fromInstance(plugin)
                .flatMap(container -> container.getDescription().getVersion())
                .orElse("unknown");
    }
}
