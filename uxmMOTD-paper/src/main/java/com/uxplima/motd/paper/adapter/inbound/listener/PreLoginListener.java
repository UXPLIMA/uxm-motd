package com.uxplima.motd.paper.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import net.kyori.adventure.audience.Audience;

import com.uxplima.motd.application.EvaluateJoin;
import com.uxplima.motd.application.message.Keys;
import com.uxplima.uxmlib.text.message.Messages;

public final class PreLoginListener implements Listener {

    private final EvaluateJoin evaluateJoin;
    private final Messages messages;

    public PreLoginListener(EvaluateJoin evaluateJoin, Messages messages) {
        this.evaluateJoin = Objects.requireNonNull(evaluateJoin, "evaluateJoin");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }
        EvaluateJoin.Joiner joiner = new EvaluateJoin.Joiner(event.getUniqueId(), event.getName(), false);

        switch (evaluateJoin.decide(joiner)) {
            case EvaluateJoin.Decision.Allowed ignored -> {}
            case EvaluateJoin.Decision.Rejected ignored ->
                event.disallow(
                        AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                        messages.render(Audience.empty(), Keys.MAINTENANCE_KICK));
        }
    }
}
