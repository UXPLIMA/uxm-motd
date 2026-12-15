package com.uxplima.motd.adapter.outbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import com.uxplima.motd.application.Settings;
import com.uxplima.motd.domain.MotdEntry;
import com.uxplima.motd.domain.PlayerCountMode;
import com.uxplima.motd.domain.Rotation;
import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.text.style.Styler;
import org.spongepowered.configurate.ConfigurationNode;

public final class PluginSettings {

    private static final int DEFAULT_BOX_WIDTH_PIXELS = 267;

    private final HoconConfig config;
    private final Styler styler;
    private final Consumer<String> warnings;
    private final List<Consumer<Settings>> reloadListeners = new CopyOnWriteArrayList<>();

    private volatile Settings current;

    public PluginSettings(HoconConfig config, Styler styler, Consumer<String> warnings) {
        this.config = Objects.requireNonNull(config, "config");
        this.styler = Objects.requireNonNull(styler, "styler");
        this.warnings = Objects.requireNonNull(warnings, "warnings");
        this.current = read();
    }

    public static boolean bringUpToDate(Path file, ClassLoader resources) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(resources, "resources");
        if (!Files.isRegularFile(file)) {
            return false;
        }
        return HoconConfig.load(file).mergeDefaults("config.conf", resources);
    }

    public static PluginSettings loadOrExtract(
            Path file, ClassLoader loader, Styler styler, Consumer<String> warnings) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(loader, "loader");
        return new PluginSettings(HoconConfig.loadOrExtract(file, "config.conf", loader), styler, warnings);
    }

    public Settings current() {
        return current;
    }

    public void onReload(Consumer<Settings> listener) {
        reloadListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void reload() {
        config.reload();
        Settings loaded = read();
        this.current = loaded;
        for (Consumer<Settings> listener : reloadListeners) {
            try {
                listener.accept(loaded);
            } catch (RuntimeException failed) {
                warnings.accept("a reload listener failed: " + failed);
            }
        }
    }

    private Settings read() {
        return new Settings(
                defaultTag(),
                entriesAt("motd", "entries"),
                rotationOf(config.getString("motd.rotation", "in-order")),
                countModeOf(config.getString("players.mode", "real"), config.getInt("players.maximum", 100)),
                config.getInt("players.offset", 0),
                styled(config.getList("hover", String.class)),
                versionAt("version", "", false),
                boxWidth(),
                new Settings.Icons(
                        config.getString("icons.normal", "icon.png"),
                        config.getString("icons.maintenance", "maintenance.png")),
                maintenance(),
                new Settings.Language(
                        config.getBoolean("language.follow-client", true), config.getString("language.force", "")));
    }

    private String defaultTag() {
        String written = config.getString("language.default", "").strip();
        return written.isEmpty() ? config.getString("locale", "en") : written;
    }

    private int boxWidth() {
        int width = config.getInt("centring.box-width-pixels", DEFAULT_BOX_WIDTH_PIXELS);
        if (width < 1) {
            warnings.accept("centring.box-width-pixels must be at least 1, using " + DEFAULT_BOX_WIDTH_PIXELS);
            return DEFAULT_BOX_WIDTH_PIXELS;
        }
        return width;
    }

    private Settings.Maintenance maintenance() {
        List<MotdEntry> entries = entriesAt("maintenance", "motd");
        return new Settings.Maintenance(
                entries.isEmpty() ? MotdEntry.empty() : entries.getFirst(),
                styled(config.getList("maintenance.hover", String.class)),
                versionAt("maintenance.version", "Maintenance", true),
                new LinkedHashSet<>(config.getList("maintenance.exempt.names", String.class)),
                uuidsAt("maintenance.exempt.uuids"));
    }

    private Settings.VersionText versionAt(String path, String fallbackText, boolean fallbackForce) {
        return new Settings.VersionText(
                config.getBoolean(path + ".enabled", false),
                style(config.getString(path + ".text", fallbackText)),
                config.getBoolean(path + ".force-mismatch", fallbackForce));
    }

    private String style(String written) {
        return styler.apply(written, Locale.forLanguageTag(defaultTag()));
    }

    private List<String> styled(List<String> written) {
        List<String> lines = new ArrayList<>(written.size());
        for (String line : written) {
            lines.add(style(line));
        }
        return List.copyOf(lines);
    }

    private List<MotdEntry> entriesAt(Object... path) {
        List<MotdEntry> entries = new ArrayList<>();
        for (ConfigurationNode node : config.nodeAt(path).childrenList()) {
            entries.add(entryOf(node));
        }
        if (entries.isEmpty()) {
            ConfigurationNode single = config.nodeAt(path);
            if (!single.node("line-1").virtual() || !single.node("line-2").virtual()) {
                entries.add(entryOf(single));
            }
        }
        return entries;
    }

    private MotdEntry entryOf(ConfigurationNode node) {
        return new MotdEntry(
                style(node.node("line-1").getString("")),
                style(node.node("line-2").getString("")),
                node.node("icon").getString(""));
    }

    private Set<UUID> uuidsAt(String path) {
        Set<UUID> ids = new LinkedHashSet<>();
        for (String raw : config.getList(path, String.class)) {
            try {
                ids.add(UUID.fromString(raw.strip()));
            } catch (IllegalArgumentException notAUuid) {
                warnings.accept(path + " holds a value that is not a UUID and was ignored: " + raw);
            }
        }
        return ids;
    }

    private Rotation rotationOf(String raw) {
        return switch (raw.strip().toLowerCase(Locale.ROOT)) {
            case "in-order", "order", "sequential" -> new Rotation.InOrder();
            case "random", "shuffled" -> new Rotation.Shuffled();
            default -> {
                warnings.accept("motd.rotation is not a rotation this plugin knows, using in-order: " + raw);
                yield new Rotation.InOrder();
            }
        };
    }

    private PlayerCountMode countModeOf(String raw, int fixedMaximum) {
        return switch (raw.strip().toLowerCase(Locale.ROOT)) {
            case "real" -> new PlayerCountMode.Real();
            case "fixed" -> new PlayerCountMode.Fixed(Math.max(0, fixedMaximum));
            case "just-one-more", "one-more" -> new PlayerCountMode.JustOneMore();
            default -> {
                warnings.accept("players.mode is not a mode this plugin knows, using real: " + raw);
                yield new PlayerCountMode.Real();
            }
        };
    }
}
