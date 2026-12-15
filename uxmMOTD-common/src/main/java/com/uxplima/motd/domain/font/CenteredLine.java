package com.uxplima.motd.domain.font;

public final class CenteredLine {

    public static final int SPACE_ADVANCE = 4;

    private CenteredLine() {}

    public static int leadingSpaces(int textWidth, int boxWidth) {
        if (textWidth < 0) {
            throw new IllegalArgumentException("a text width cannot be negative, got: " + textWidth);
        }
        if (boxWidth < 0) {
            throw new IllegalArgumentException("a box width cannot be negative, got: " + boxWidth);
        }
        if (textWidth >= boxWidth) {
            return 0;
        }
        return (boxWidth - textWidth) / 2 / SPACE_ADVANCE;
    }

    public static String padding(int textWidth, int boxWidth) {
        return " ".repeat(leadingSpaces(textWidth, boxWidth));
    }
}
