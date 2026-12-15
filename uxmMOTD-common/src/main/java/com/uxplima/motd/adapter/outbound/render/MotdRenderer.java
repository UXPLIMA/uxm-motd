package com.uxplima.motd.adapter.outbound.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import com.uxplima.motd.domain.PlayerCount;
import com.uxplima.motd.domain.font.CenteredLine;
import com.uxplima.uxmlib.text.Text;

public final class MotdRenderer {

    private static final String CENTER = "center";

    private static final String ONLINE = "online";

    private static final String MAXIMUM = "max";

    private static final Pattern OPENING_TAG = Pattern.compile("^\\s*<" + CENTER + ">", Pattern.CASE_INSENSITIVE);
    private static final Pattern CLOSING_TAG = Pattern.compile("</" + CENTER + ">\\s*$", Pattern.CASE_INSENSITIVE);

    private static final LegacyComponentSerializer NAME_CODES = LegacyComponentSerializer.builder()
            .character(LegacyComponentSerializer.SECTION_CHAR)
            .build();

    private final ComponentWidth widths;

    public MotdRenderer(ComponentWidth widths) {
        this.widths = Objects.requireNonNull(widths, "widths");
    }

    public static TagResolver counts(PlayerCount players) {
        Objects.requireNonNull(players, "players");
        return TagResolver.resolver(
                Text.placeholder(ONLINE, Integer.toString(players.online())),
                Text.placeholder(MAXIMUM, Integer.toString(players.max())));
    }

    public Component line(String template, int boxWidthPixels, TagResolver... resolvers) {
        Objects.requireNonNull(template, "template");
        String stripped = OPENING_TAG.matcher(template).replaceFirst("");
        if (stripped.equals(template)) {
            return Text.mini(template, resolvers);
        }
        Component rendered = Text.mini(CLOSING_TAG.matcher(stripped).replaceFirst(""), resolvers);
        String padding = CenteredLine.padding(widths.of(rendered), boxWidthPixels);
        return padding.isEmpty() ? rendered : Component.text(padding).append(rendered);
    }

    public Component description(List<String> lines, int boxWidthPixels, TagResolver... resolvers) {
        Objects.requireNonNull(lines, "lines");
        List<Component> rendered = new ArrayList<>();
        for (String line : lines.subList(0, Math.min(2, lines.size()))) {
            rendered.add(line(line, boxWidthPixels, resolvers));
        }
        return switch (rendered.size()) {
            case 0 -> Component.empty();
            case 1 -> rendered.getFirst();
            default -> rendered.getFirst().append(Component.newline()).append(rendered.get(1));
        };
    }

    public String legacyLine(String template, TagResolver... resolvers) {
        Objects.requireNonNull(template, "template");
        return NAME_CODES.serialize(line(template, 0, resolvers));
    }
}
