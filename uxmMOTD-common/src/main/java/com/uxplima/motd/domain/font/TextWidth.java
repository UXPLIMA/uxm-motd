package com.uxplima.motd.domain.font;

import java.util.Objects;

public final class TextWidth {

    private final GlyphAdvances advances;

    public TextWidth(GlyphAdvances advances) {
        this.advances = Objects.requireNonNull(advances, "advances");
    }

    public int of(String text, boolean bold) {
        Objects.requireNonNull(text, "text");
        int total = 0;
        int index = 0;
        while (index < text.length()) {
            int codepoint = text.codePointAt(index);
            total += advances.advanceOf(codepoint, bold);
            index += Character.charCount(codepoint);
        }
        return total;
    }
}
