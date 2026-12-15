package com.uxplima.motd.velocity.adapter.outbound;

import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import com.uxplima.motd.adapter.outbound.FaviconFile;
import com.velocitypowered.api.util.Favicon;
import org.jspecify.annotations.Nullable;

public final class VelocityIcons {

    private final Consumer<String> warnings;

    private volatile Map<String, Favicon> loaded = Map.of();
    private volatile String fallbackFile = "";

    private volatile int named;

    public VelocityIcons(Consumer<String> warnings) {
        this.warnings = Objects.requireNonNull(warnings, "warnings");
    }

    public void load(Path folder, String fallbackFile, Collection<String> files) {
        Objects.requireNonNull(folder, "folder");
        Objects.requireNonNull(files, "files");
        this.named = files.size();
        Map<String, Favicon> icons = new LinkedHashMap<>();
        for (String file : files) {
            Favicon icon = read(folder.resolve(file));
            if (icon != null) {
                icons.put(file, icon);
            }
        }
        this.loaded = Map.copyOf(icons);
        this.fallbackFile = Objects.requireNonNull(fallbackFile, "fallbackFile");
    }

    public @Nullable Favicon iconFor(String file) {
        Objects.requireNonNull(file, "file");
        Map<String, Favicon> icons = loaded;
        Favicon icon = icons.get(file);
        return icon != null ? icon : icons.get(fallbackFile);
    }

    private @Nullable Favicon read(Path file) {
        switch (FaviconFile.load(file)) {
            case FaviconFile.Result.Loaded loaded -> {
                return Favicon.create(loaded.image());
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
