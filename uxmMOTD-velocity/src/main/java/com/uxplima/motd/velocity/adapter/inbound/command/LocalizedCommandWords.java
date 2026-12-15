package com.uxplima.motd.velocity.adapter.inbound.command;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.uxplima.motd.adapter.outbound.LanguageTags;
import com.velocitypowered.api.event.EventHandler;
import com.velocitypowered.api.event.command.PlayerAvailableCommandsEvent;

public final class LocalizedCommandWords implements EventHandler<PlayerAvailableCommandsEvent> {

    private final Map<String, List<String>> tagsByWord;

    public LocalizedCommandWords(Map<String, List<String>> tagsByWord) {
        Objects.requireNonNull(tagsByWord, "tagsByWord");
        Map<String, List<String>> copy = new LinkedHashMap<>();
        tagsByWord.forEach((word, tags) -> copy.put(word.toLowerCase(Locale.ROOT), List.copyOf(tags)));
        this.tagsByWord = Map.copyOf(copy);
    }

    @Override
    public void execute(PlayerAvailableCommandsEvent event) {
        if (tagsByWord.isEmpty()) {
            return;
        }
        Locale reads = event.getPlayer().getEffectiveLocale();
        tagsByWord.forEach((word, tags) -> {
            boolean reader = reads != null && tags.stream().anyMatch(tag -> LanguageTags.matches(tag, reads));
            if (!reader) {
                event.getRootNode().removeChildByName(word);
            }
        });
    }
}
