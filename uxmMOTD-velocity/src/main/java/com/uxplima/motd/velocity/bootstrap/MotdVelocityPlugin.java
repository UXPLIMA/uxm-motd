package com.uxplima.motd.velocity.bootstrap;

import java.nio.file.Path;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.bstats.velocity.Metrics;
import org.slf4j.Logger;

public final class MotdVelocityPlugin {

    private static final int METRICS_ID = 34262;

    private final ProxyServer proxy;
    private final Logger logger;
    private final Path dataDirectory;
    private final Metrics.Factory metrics;

    @Inject
    public MotdVelocityPlugin(
            ProxyServer proxy, Logger logger, @DataDirectory Path dataDirectory, Metrics.Factory metrics) {
        this.proxy = proxy;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
        this.metrics = metrics;
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        new PluginModule(this, proxy, logger, dataDirectory).wire();
        metrics.make(this, METRICS_ID);
    }
}
