package com.uxplima.motd.velocity.adapter.inbound.listener;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.motd.adapter.outbound.render.MotdRenderer;
import com.uxplima.motd.application.ComposePing;
import com.uxplima.motd.application.PingRequest;
import com.uxplima.motd.application.PingView;
import com.uxplima.motd.application.Settings;
import com.uxplima.motd.velocity.adapter.outbound.VelocityIcons;
import com.velocitypowered.api.event.EventHandler;
import com.velocitypowered.api.event.proxy.ProxyPingEvent;
import com.velocitypowered.api.proxy.server.ServerPing;
import com.velocitypowered.api.util.Favicon;

public final class ProxyPingListener implements EventHandler<ProxyPingEvent> {

    private static final int NO_SUCH_PROTOCOL = -1;

    private final ComposePing composePing;
    private final MotdRenderer renderer;
    private final Supplier<Settings> settings;
    private final VelocityIcons icons;

    public ProxyPingListener(
            ComposePing composePing, MotdRenderer renderer, Supplier<Settings> settings, VelocityIcons icons) {
        this.composePing = Objects.requireNonNull(composePing, "composePing");
        this.renderer = Objects.requireNonNull(renderer, "renderer");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.icons = Objects.requireNonNull(icons, "icons");
    }

    @Override
    public void execute(ProxyPingEvent event) {
        ServerPing incoming = event.getPing();
        ServerPing.Players players = incoming.getPlayers().orElseGet(() -> new ServerPing.Players(0, 0, List.of()));

        PingView view = composePing.run(new PingRequest(players.getOnline(), players.getMax()));
        int box = settings.get().centreBoxPixels();
        TagResolver counts = MotdRenderer.counts(view.players());

        ServerPing.Builder reply = incoming.asBuilder()
                .description(renderer.description(view.descriptionLines(), box, counts))
                .onlinePlayers(view.players().online())
                .maximumPlayers(view.players().max())
                .clearSamplePlayers()
                .samplePlayers(sample(view, counts));

        view.versionText()
                .ifPresent(text -> reply.version(new ServerPing.Version(
                        view.forceProtocolMismatch()
                                ? NO_SUCH_PROTOCOL
                                : incoming.getVersion().getProtocol(),
                        renderer.legacyLine(text, counts))));

        Favicon icon = icons.iconFor(view.iconFile());
        if (icon != null) {
            reply.favicon(icon);
        }
        event.setPing(reply.build());
    }

    private List<ServerPing.SamplePlayer> sample(PingView view, TagResolver counts) {
        List<ServerPing.SamplePlayer> sample = new ArrayList<>();
        for (String line : view.hoverLines()) {
            sample.add(new ServerPing.SamplePlayer(renderer.legacyLine(line, counts), UUID.randomUUID()));
        }
        return sample;
    }
}
