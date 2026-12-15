package com.uxplima.motd.paper.adapter.inbound.listener;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.util.CachedServerIcon;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import com.uxplima.motd.adapter.outbound.render.MotdRenderer;
import com.uxplima.motd.application.ComposePing;
import com.uxplima.motd.application.PingRequest;
import com.uxplima.motd.application.PingView;
import com.uxplima.motd.application.Settings;
import com.uxplima.motd.paper.adapter.outbound.PaperIcons;

public final class PingListener implements Listener {

    private static final int NO_SUCH_PROTOCOL = -1;

    private final ComposePing composePing;
    private final MotdRenderer renderer;
    private final Supplier<Settings> settings;
    private final PaperIcons icons;

    public PingListener(ComposePing composePing, MotdRenderer renderer, Supplier<Settings> settings, PaperIcons icons) {
        this.composePing = Objects.requireNonNull(composePing, "composePing");
        this.renderer = Objects.requireNonNull(renderer, "renderer");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.icons = Objects.requireNonNull(icons, "icons");
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onPing(PaperServerListPingEvent event) {
        PingView view = composePing.run(new PingRequest(event.getNumPlayers(), event.getMaxPlayers()));
        int box = settings.get().centreBoxPixels();
        TagResolver counts = MotdRenderer.counts(view.players());

        event.motd(renderer.description(view.descriptionLines(), box, counts));
        event.setNumPlayers(view.players().online());
        event.setMaxPlayers(view.players().max());

        List<PaperServerListPingEvent.ListedPlayerInfo> listed = event.getListedPlayers();
        listed.clear();
        for (String line : view.hoverLines()) {
            listed.add(new PaperServerListPingEvent.ListedPlayerInfo(
                    renderer.legacyLine(line, counts), UUID.randomUUID()));
        }

        view.versionText().ifPresent(text -> {
            event.setVersion(renderer.legacyLine(text, counts));
            if (view.forceProtocolMismatch()) {
                event.setProtocolVersion(NO_SUCH_PROTOCOL);
            }
        });

        CachedServerIcon icon = icons.iconFor(view.iconFile());
        if (icon != null) {
            event.setServerIcon(icon);
        }
    }
}
