package com.uxplima.motd.paper.bootstrap;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;

import org.bukkit.plugin.java.JavaPlugin;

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
import com.uxplima.motd.paper.adapter.inbound.command.MotdCommand;
import com.uxplima.motd.paper.adapter.inbound.listener.PingListener;
import com.uxplima.motd.paper.adapter.inbound.listener.PreLoginListener;
import com.uxplima.motd.paper.adapter.outbound.PaperIcons;
import com.uxplima.uxmlib.command.annotation.AnnotatedCommands;
import com.uxplima.uxmlib.command.annotation.CommandMessages;
import com.uxplima.uxmlib.command.annotation.ConfiguredCommands;
import com.uxplima.uxmlib.command.annotation.ParamResolvers;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.scheduler.PaperScheduler;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;

final class PluginModule {

    private final JavaPlugin plugin;
    private final Consumer<String> warnings;

    PluginModule(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.warnings = message -> plugin.getSLF4JLogger().warn(message);
    }

    private void mergeShippedConfig(Path folder) {
        Path file = folder.resolve("config.conf");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            if (PluginSettings.bringUpToDate(file, getClass().getClassLoader())) {
                plugin.getSLF4JLogger()
                        .info("config.conf has the keys this release adds. Nothing you wrote changed, and the"
                                + " file as it was is in backups/.");
            }
        } catch (RuntimeException unreadable) {
            warnings.accept("config.conf could not be brought up to date: " + unreadable.getMessage());
        }
    }

    void wire() {
        Path folder = plugin.getDataFolder().toPath();
        mergeShippedConfig(folder);
        ShippedIcons.extractIfAbsent(folder, getClass().getClassLoader(), ShippedIcons.SHIPPED, warnings);
        Styler styler =
                Themes.loadOrExtract(folder.resolve("theme.conf"), getClass().getClassLoader(), warnings);
        PluginSettings settings = PluginSettings.loadOrExtract(
                folder.resolve("config.conf"), getClass().getClassLoader(), styler, warnings);
        Settings snapshot = settings.current();

        Messages messages = MessageCatalogs.load(
                folder.resolve("messages"),
                getClass().getClassLoader(),
                styler,
                AudienceLocales.of(snapshot),
                warnings);

        settings.onReload(current -> {
            styler.reload(
                    Themes.themeOf(folder.resolve("theme.conf"), getClass().getClassLoader(), warnings));
            MessageCatalogs.reload(
                    messages,
                    folder.resolve("messages"),
                    getClass().getClassLoader(),
                    styler,
                    AudienceLocales.of(current),
                    warnings);
        });

        MaintenanceStore maintenanceStore = FileMaintenanceStore.at(folder.resolve("maintenance.conf"));
        MaintenanceSwitch maintenance = new MaintenanceSwitch(maintenanceStore);

        MotdRenderer renderer = new MotdRenderer(new ComponentWidth(new TextWidth(GlyphAdvances.defaultFont())));
        ComposePing composePing =
                new ComposePing(settings::current, new MotdPicker(RandomGenerator.getDefault()), maintenanceStore);

        PaperIcons icons = new PaperIcons(plugin.getServer(), warnings);
        icons.load(folder, snapshot.icons().normalFile(), snapshot.iconFiles());
        settings.onReload(current -> icons.load(folder, current.icons().normalFile(), current.iconFiles()));

        plugin.getServer()
                .getPluginManager()
                .registerEvents(new PingListener(composePing, renderer, settings::current, icons), plugin);
        plugin.getServer()
                .getPluginManager()
                .registerEvents(
                        new PreLoginListener(new EvaluateJoin(settings::current, maintenanceStore), messages), plugin);

        registerCommands(folder, settings, maintenance, messages, icons);
    }

    private void registerCommands(
            Path folder, PluginSettings settings, MaintenanceSwitch maintenance, Messages messages, PaperIcons icons) {
        Path commands = folder.resolve("commands.conf");
        CommandDefinitions definitions =
                CommandDefinitions.loadOrExtract(commands, getClass().getClassLoader());
        if (!definitions.isEnabled(MotdCommand.KEY, MotdCommand.KEY)) {
            return;
        }

        Scheduler scheduler = new PaperScheduler(plugin);
        ParamResolvers resolvers = ParamResolvers.withDefaults()
                .messages(CommandMessages.fromCatalogue(messages))
                .replacer(FromConfig.class, ConfiguredCommands.load(commands).replacer());
        MotdCommand command = new MotdCommand(
                settings,
                maintenance,
                messages,
                plugin.getPluginMeta().getVersion(),
                scheduler,
                () -> java.util.List.of(
                        PluginHealth.content(() -> settings.current().motds().size()),
                        PluginHealth.icons(icons::named, icons::read)));

        AnnotatedCommands.register(plugin, command, resolvers, scheduler);
    }
}
