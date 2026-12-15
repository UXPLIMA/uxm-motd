package com.uxplima.motd.adapter.outbound;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import org.spongepowered.configurate.ConfigurationNode;

public final class LanguageTags {

    private static final Pattern SHAPE = Pattern.compile("[A-Za-z]{2,8}([-_][A-Za-z0-9]{1,8})*");

    private LanguageTags() {}

    public static Optional<String> normalize(String raw) {
        Objects.requireNonNull(raw, "raw");
        String trimmed = raw.strip();
        if (!SHAPE.matcher(trimmed).matches()) {
            return Optional.empty();
        }
        Locale locale = Locale.forLanguageTag(trimmed.replace('_', '-'));
        return locale.getLanguage().isEmpty() ? Optional.empty() : Optional.of(locale.toLanguageTag());
    }

    public static boolean matches(String tag, Locale locale) {
        Objects.requireNonNull(tag, "tag");
        Objects.requireNonNull(locale, "locale");
        Locale wanted = Locale.forLanguageTag(tag);
        if (!wanted.getLanguage().equalsIgnoreCase(locale.getLanguage())) {
            return false;
        }
        return wanted.getCountry().isEmpty() || wanted.getCountry().equalsIgnoreCase(locale.getCountry());
    }

    static Map<String, List<String>> wordsIn(ConfigurationNode node) {
        Objects.requireNonNull(node, "node");
        if (!node.isMap()) {
            return Map.of();
        }
        Map<String, List<String>> byTag = new LinkedHashMap<>();
        node.childrenMap()
                .forEach((rawTag, words) -> normalize(String.valueOf(rawTag)).ifPresent(tag -> {
                    List<String> kept = byTag.computeIfAbsent(tag, ignored -> new ArrayList<>());
                    for (ConfigurationNode word : words.childrenList()) {
                        String text = word.getString("").strip();
                        if (!text.isEmpty() && !text.contains(" ") && !kept.contains(text)) {
                            kept.add(text);
                        }
                    }
                }));
        byTag.values().removeIf(List::isEmpty);
        return byTag;
    }
}
