package com.uxplima.motd.adapter.outbound;

import java.nio.file.Path;
import java.util.Objects;

import com.uxplima.motd.application.port.MaintenanceStore;
import com.uxplima.uxmlib.config.ConfigException;
import com.uxplima.uxmlib.config.HoconConfig;
import org.spongepowered.configurate.serialize.SerializationException;

public final class FileMaintenanceStore implements MaintenanceStore {

    private static final String PATH = "enabled";

    private final HoconConfig file;
    private volatile boolean enabled;

    public FileMaintenanceStore(HoconConfig file) {
        this.file = Objects.requireNonNull(file, "file");
        this.enabled = file.getBoolean(PATH, false);
    }

    public static FileMaintenanceStore at(Path path) {
        Objects.requireNonNull(path, "path");
        return new FileMaintenanceStore(HoconConfig.load(path));
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public synchronized void enabled(boolean wanted) {
        try {
            file.nodeAt(PATH).set(wanted);
        } catch (SerializationException cannotWrite) {
            throw new ConfigException("cannot set the maintenance flag", cannotWrite);
        }
        file.save();
        this.enabled = wanted;
    }
}
