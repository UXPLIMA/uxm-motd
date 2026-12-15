package com.uxplima.motd.velocity.adapter.inbound.listener;

import java.util.Objects;

import com.uxplima.motd.application.EvaluateJoin;
import com.uxplima.motd.application.message.Keys;
import com.uxplima.uxmlib.text.message.Messages;
import com.velocitypowered.api.event.EventHandler;
import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.proxy.Player;

public final class LoginListener implements EventHandler<LoginEvent> {

    public static final String BYPASS_PERMISSION = "uxmmotd.maintenance.bypass";

    private final EvaluateJoin evaluateJoin;
    private final Messages messages;

    public LoginListener(EvaluateJoin evaluateJoin, Messages messages) {
        this.evaluateJoin = Objects.requireNonNull(evaluateJoin, "evaluateJoin");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    @Override
    public void execute(LoginEvent event) {
        if (!event.getResult().isAllowed()) {
            return;
        }
        Player player = event.getPlayer();
        EvaluateJoin.Joiner joiner = new EvaluateJoin.Joiner(
                player.getUniqueId(), player.getUsername(), player.hasPermission(BYPASS_PERMISSION));

        switch (evaluateJoin.decide(joiner)) {
            case EvaluateJoin.Decision.Allowed ignored -> {}
            case EvaluateJoin.Decision.Rejected ignored ->
                event.setResult(ResultedEvent.ComponentResult.denied(messages.render(player, Keys.MAINTENANCE_KICK)));
        }
    }
}
