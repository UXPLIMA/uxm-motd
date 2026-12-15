package com.uxplima.motd.adapter.outbound.render;

import java.util.List;
import java.util.Objects;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import com.uxplima.motd.domain.font.TextWidth;

public final class ComponentWidth {

    private final TextWidth widths;

    public ComponentWidth(TextWidth widths) {
        this.widths = Objects.requireNonNull(widths, "widths");
    }

    public int of(Component component) {
        Objects.requireNonNull(component, "component");
        return of(component, false);
    }

    private int of(Component component, boolean inheritedBold) {
        boolean bold =
                switch (component.style().decoration(TextDecoration.BOLD)) {
                    case TRUE -> true;
                    case FALSE -> false;
                    case NOT_SET -> inheritedBold;
                };

        int total;
        if (component instanceof TextComponent text) {
            total = widths.of(text.content(), bold);
        } else {
            total = widths.of(PlainTextComponentSerializer.plainText().serialize(component.children(List.of())), bold);
        }
        for (Component child : component.children()) {
            total += of(child, bold);
        }
        return total;
    }
}
