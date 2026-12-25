package com.uxplima.motd.velocity.adapter.inbound.command;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.uxplima.motd.adapter.outbound.CommandDefinitions;
import com.uxplima.motd.adapter.outbound.LanguageTags;
import com.uxplima.motd.adapter.outbound.PluginSettings;
import com.uxplima.motd.application.MaintenanceSwitch;
import com.uxplima.motd.application.message.Keys;
import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthLines;
import com.uxplima.uxmlib.health.HealthReport;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import org.jspecify.annotations.Nullable;

public final class MotdCommand {

    public static final String KEY = "uxmmotd";

    private static final String RELOAD_PERMISSION = "uxmmotd.admin.reload";
    private static final String VERSION_PERMISSION = "uxmmotd.admin.version";
    private static final String MAINTENANCE_PERMISSION = "uxmmotd.admin.maintenance";
    private static final String DOCTOR_PERMISSION = "uxmmotd.admin.doctor";

    private final PluginSettings settings;
    private final MaintenanceSwitch maintenance;
    private final Messages messages;
    private final String version;
    private final Supplier<List<HealthCheck>> health;
    private final Executor lane;

    public MotdCommand(
            PluginSettings settings,
            MaintenanceSwitch maintenance,
            Messages messages,
            String version,
            Supplier<List<HealthCheck>> health,
            Executor lane) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.maintenance = Objects.requireNonNull(maintenance, "maintenance");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.version = Objects.requireNonNull(version, "version");
        this.health = Objects.requireNonNull(health, "health");
        this.lane = Objects.requireNonNull(lane, "lane");
    }

    public void register(CommandManager commands, CommandDefinitions definitions) {
        Objects.requireNonNull(commands, "commands");
        Objects.requireNonNull(definitions, "definitions");
        CommandDefinitions.Entry entry = definitions.entryOf(KEY, KEY);
        if (!entry.enabled()) {
            return;
        }
        List<String> aliases = new ArrayList<>(entry.aliases());
        entry.localizedAliases()
                .values()
                .forEach(words -> words.stream()
                        .filter(word -> !word.equals(entry.name()) && !aliases.contains(word))
                        .forEach(aliases::add));
        commands.register(
                commands.metaBuilder(entry.name())
                        .aliases(aliases.toArray(new String[0]))
                        .plugin(this)
                        .build(),
                new BrigadierCommand(nodeFrom(definitions)));
    }

    public LocalizedCommandWords localizedWords(CommandDefinitions definitions) {
        Objects.requireNonNull(definitions, "definitions");
        Map<String, List<String>> tagsByWord = new LinkedHashMap<>();
        CommandDefinitions.Entry entry = definitions.entryOf(KEY, KEY);
        if (entry.enabled()) {
            entry.localizedAliases()
                    .forEach((tag, words) -> words.forEach(word -> tagsByWord
                            .computeIfAbsent(word, ignored -> new ArrayList<>())
                            .add(tag)));
        }
        return new LocalizedCommandWords(tagsByWord);
    }

    public LiteralCommandNode<CommandSource> nodeFrom(CommandDefinitions definitions) {
        Objects.requireNonNull(definitions, "definitions");
        return node(definitions.entryOf(KEY, KEY).name(), definitions);
    }

    public LiteralCommandNode<CommandSource> node(String label, CommandDefinitions definitions) {
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(definitions, "definitions");
        LiteralArgumentBuilder<CommandSource> root = BrigadierCommand.literalArgumentBuilder(label);
        word(definitions, "reload", RELOAD_PERMISSION, context -> reload(context.getSource()))
                .forEach(root::then);
        word(definitions, "version", VERSION_PERMISSION, context -> {
                    messages.send(context.getSource(), Keys.VERSION, Text.placeholder("version", version));
                    return BrigadierCommand.FORWARD;
                })
                .forEach(root::then);
        maintenance(definitions).forEach(root::then);
        word(definitions, "doctor", DOCTOR_PERMISSION, context -> doctor(context.getSource()))
                .forEach(root::then);
        return root.build();
    }

    private List<LiteralArgumentBuilder<CommandSource>> maintenance(CommandDefinitions definitions) {
        List<LiteralArgumentBuilder<CommandSource>> spellings =
                word(definitions, "maintenance", MAINTENANCE_PERMISSION, null);
        for (LiteralArgumentBuilder<CommandSource> parent : spellings) {
            under(definitions, "maintenance-on", "on", context -> turn(context.getSource(), true))
                    .forEach(parent::then);
            under(definitions, "maintenance-off", "off", context -> turn(context.getSource(), false))
                    .forEach(parent::then);
            under(definitions, "maintenance-status", "status", context -> status(context.getSource()))
                    .forEach(parent::then);
        }
        return spellings;
    }

    private List<LiteralArgumentBuilder<CommandSource>> word(
            CommandDefinitions definitions, String key, String permission, @Nullable Command<CommandSource> runs) {
        CommandDefinitions.Entry entry = definitions.subcommandOf(KEY, key, key);
        return spellings(entry, runs, source -> source.hasPermission(permission));
    }

    private List<LiteralArgumentBuilder<CommandSource>> under(
            CommandDefinitions definitions, String key, String fallback, Command<CommandSource> runs) {
        CommandDefinitions.Entry entry = definitions.subcommandOf(KEY, key, fallback);
        return spellings(entry, runs, source -> true);
    }

    private static List<LiteralArgumentBuilder<CommandSource>> spellings(
            CommandDefinitions.Entry entry, @Nullable Command<CommandSource> runs, Predicate<CommandSource> allowed) {
        if (!entry.enabled()) {
            return List.of();
        }
        String own = lastWord(entry.name());
        List<LiteralArgumentBuilder<CommandSource>> built = new ArrayList<>();
        List<String> plain = new ArrayList<>(List.of(own));
        entry.aliases().stream()
                .map(String::strip)
                .filter(word -> !word.isEmpty() && !plain.contains(word))
                .forEach(plain::add);
        plain.forEach(word -> built.add(literal(word, runs, allowed)));
        Map<String, List<String>> tagsByWord = new LinkedHashMap<>();
        entry.localizedAliases()
                .forEach((tag, words) -> words.stream()
                        .filter(word -> !plain.contains(word))
                        .forEach(word -> tagsByWord
                                .computeIfAbsent(word, ignored -> new ArrayList<>())
                                .add(tag)));
        tagsByWord.forEach((word, tags) -> built.add(literal(word, runs, allowed.and(readersOf(tags)))));
        return built;
    }

    private static LiteralArgumentBuilder<CommandSource> literal(
            String word, @Nullable Command<CommandSource> runs, Predicate<CommandSource> allowed) {
        LiteralArgumentBuilder<CommandSource> node =
                BrigadierCommand.literalArgumentBuilder(word).requires(allowed);
        return runs == null ? node : node.executes(runs);
    }

    private static Predicate<CommandSource> readersOf(List<String> tags) {
        return source -> {
            if (!(source instanceof Player player)) {
                return true;
            }
            Locale reads = player.getEffectiveLocale();
            return reads != null && tags.stream().anyMatch(tag -> LanguageTags.matches(tag, reads));
        };
    }

    private static String lastWord(String written) {
        String trimmed = written.strip();
        int space = trimmed.lastIndexOf(' ');
        return space < 0 ? trimmed : trimmed.substring(space + 1);
    }

    private int doctor(CommandSource source) {
        messages.send(source, Keys.DOCTOR_HEADER);
        lane.execute(() -> say(source, HealthReport.run(health.get())));
        return BrigadierCommand.FORWARD;
    }

    private void say(CommandSource source, HealthReport report) {
        HealthLines lines = new HealthLines(messages, Keys.DOCTOR_CHECKS);
        for (HealthReport.Entry entry : report.entries()) {
            messages.send(
                    source,
                    switch (entry.result().status()) {
                        case OK -> Keys.DOCTOR_OK;
                        case WARN -> Keys.DOCTOR_WARN;
                        case FAIL -> Keys.DOCTOR_FAIL;
                    },
                    Text.component("check", lines.name(source, entry)),
                    Text.component("said", lines.said(source, entry)));
        }
        messages.send(source, report.hasFailure() ? Keys.DOCTOR_UNWELL : Keys.DOCTOR_WELL);
    }

    private int reload(CommandSource source) {
        long startedAt = System.nanoTime();
        try {
            settings.reload();
        } catch (RuntimeException reloadFailed) {
            messages.send(source, Keys.RELOAD_FAILED);
            throw reloadFailed;
        }
        long millis = (System.nanoTime() - startedAt) / 1_000_000L;
        messages.send(source, Keys.RELOADED, Text.placeholder("ms", String.valueOf(millis)));
        return BrigadierCommand.FORWARD;
    }

    private int turn(CommandSource source, boolean on) {
        MaintenanceSwitch.Outcome outcome = maintenance.turn(on);
        MessageKey key =
                switch (outcome) {
                    case MaintenanceSwitch.Outcome.Changed changed ->
                        changed.nowOn() ? Keys.MAINTENANCE_TURNED_ON : Keys.MAINTENANCE_TURNED_OFF;
                    case MaintenanceSwitch.Outcome.Unchanged unchanged ->
                        unchanged.nowOn() ? Keys.MAINTENANCE_ALREADY_ON : Keys.MAINTENANCE_ALREADY_OFF;
                };
        messages.send(source, key);
        return BrigadierCommand.FORWARD;
    }

    private int status(CommandSource source) {
        messages.send(source, maintenance.isOn() ? Keys.MAINTENANCE_STATUS_ON : Keys.MAINTENANCE_STATUS_OFF);
        return BrigadierCommand.FORWARD;
    }
}
