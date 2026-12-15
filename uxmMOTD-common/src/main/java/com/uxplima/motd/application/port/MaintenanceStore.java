package com.uxplima.motd.application.port;

public interface MaintenanceStore {

    boolean isEnabled();

    void enabled(boolean enabled);
}
