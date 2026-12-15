package com.uxplima.motd.paper.adapter.outbound;

import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import org.bukkit.Server;
import org.bukkit.util.CachedServerIcon;

import com.uxplima.motd.adapter.outbound.FaviconFile;
import org.jspecify.annotations.Nullable;

public final class PaperIcons {

    private final Server server;
    private final Consumer<String> warnings;

    private volatile Map<String, CachedServerIcon> loaded = Map.of();
    private volatile String fallbackFile = "";

    private volatile int named;

    public PaperIcons(Server server, Consumer<String> warnings) {
        this.server = Objects.requireNonNull(server, "server");
        this.warnings = Objects.requireNonNull(warnings, "warnings");
    }

    public void load(Path folder, String fallbackFile, Collection<String> files) {
        Objects.requireNonNull(folder, "folder");
        Objects.requireNonNull(files, "files");
        this.named = files.size();
        Map<String, CachedServerIcon> icons = new LinkedHashMap<>();
        for (String file : files) {
            CachedServerIcon icon = read(folder.resolve(file));
            if (icon != null) {
                icons.put(file, icon);
            }
        }
        this.loaded = Map.copyOf(icons);
        this.fallbackFile = Objects.requireNonNull(fallbackFile, "fallbackFile");
    }

    public @Nullable CachedServerIcon iconFor(String file) {
        Objects.requireNonNull(file, "file");
        Map<String, CachedServerIcon> icons = loaded;
        CachedServerIcon icon = icons.get(file);
        return icon != null ? icon : icons.get(fallbackFile);
    }

    private @Nullable CachedServerIcon read(Path file) {
        switch (FaviconFile.load(file)) {
            case FaviconFile.Result.Loaded loaded -> {
                try {
                    return server.loadServerIcon(loaded.image());
                } catch (Exception rejected) {
                    warnings.accept("the server refused the icon " + file + ": " + rejected.getMessage());
                    return null;
                }
            }
            case FaviconFile.Result.Absent ignored -> {
                return null;
            }
            case FaviconFile.Result.WrongSize wrong -> {
                warnings.accept("the icon " + wrong.file() + " is " + wrong.width() + " by " + wrong.height()
                        + " pixels and must be " + FaviconFile.REQUIRED_SIZE + " by " + FaviconFile.REQUIRED_SIZE);
                return null;
            }
            case FaviconFile.Result.Unreadable unreadable -> {
                warnings.accept("cannot read the icon " + unreadable.file() + ": " + unreadable.reason());
                return null;
            }
        }
    }

    public int named() {
        return named;
    }

    public int read() {
        return loaded.size();
    }
}
