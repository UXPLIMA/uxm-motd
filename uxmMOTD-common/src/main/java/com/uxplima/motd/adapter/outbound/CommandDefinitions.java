package com.uxplima.motd.adapter.outbound;

import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.uxplima.uxmlib.config.HoconConfig;

public final class CommandDefinitions {

    public record Entry(
            String name, List<String> aliases, boolean enabled, Map<String, List<String>> localizedAliases) {

        public Entry {
            Objects.requireNonNull(name, "name");
            aliases = List.copyOf(Objects.requireNonNull(aliases, "aliases"));
            Map<String, List<String>> copy = new LinkedHashMap<>();
            Objects.requireNonNull(localizedAliases, "localizedAliases")
                    .forEach((tag, words) -> copy.put(tag, List.copyOf(words)));
            localizedAliases = Collections.unmodifiableMap(copy);
            if (name.isBlank()) {
                throw new IllegalArgumentException("a command name must not be blank");
            }
        }

        public Entry(String name, List<String> aliases, boolean enabled) {
            this(name, aliases, enabled, Map.of());
        }
    }

    private final HoconConfig config;

    private CommandDefinitions(HoconConfig config) {
        this.config = config;
    }

    public static CommandDefinitions load(Path file) {
        Objects.requireNonNull(file, "file");
        return new CommandDefinitions(HoconConfig.load(file));
    }

    public static CommandDefinitions loadOrExtract(Path file, ClassLoader loader) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(loader, "loader");
        return new CommandDefinitions(HoconConfig.loadOrExtract(file, "commands.conf", loader));
    }

    public Entry entryOf(String key, String fallbackName) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(fallbackName, "fallbackName");
        String base = "commands." + key + ".";
        return new Entry(
                config.getString(base + "name", fallbackName),
                config.getList(base + "aliases", String.class),
                config.getBoolean(base + "enabled", true),
                LanguageTags.wordsIn(config.nodeAt("commands", key, "localized-aliases")));
    }

    public Entry subcommandOf(String root, String key, String fallbackName) {
        Objects.requireNonNull(root, "root");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(fallbackName, "fallbackName");
        String base = "commands." + root + ".subcommands." + key + ".";
        return new Entry(
                config.getString(base + "name", fallbackName),
                config.getList(base + "aliases", String.class),
                config.getBoolean(base + "enabled", true),
                LanguageTags.wordsIn(config.nodeAt("commands", root, "subcommands", key, "localized-aliases")));
    }

    public boolean isEnabled(String key, String fallbackName) {
        return entryOf(key, fallbackName).enabled();
    }
}
