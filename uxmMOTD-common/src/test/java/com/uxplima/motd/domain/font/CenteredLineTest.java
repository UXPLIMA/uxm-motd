package com.uxplima.motd.domain.font;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

class CenteredLineTest {

    @Test
    void halfTheFreeRoomBecomesSpaces() {
        assertThat(CenteredLine.leadingSpaces(170, 270)).isEqualTo(12);
        assertThat(CenteredLine.padding(170, 270)).isEqualTo(" ".repeat(12));
    }

    @Test
    void aLineAsWideAsTheBoxGetsNoPadding() {
        assertThat(CenteredLine.leadingSpaces(270, 270)).isZero();
        assertThat(CenteredLine.leadingSpaces(400, 270)).isZero();
    }

    @Test
    void negativeWidthsAreRefused() {
        assertThatThrownBy(() -> CenteredLine.leadingSpaces(-1, 270)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CenteredLine.leadingSpaces(10, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void textWidthSumsTheAdvancesAndAddsTheBoldPixel() {
        GlyphAdvances table = GlyphAdvances.parse(List.of("# a comment", "", "41 5a 5", "69 69 1", "200b 200b 0"));
        TextWidth width = new TextWidth(table);

        assertThat(width.of("AB", false)).isEqualTo(10);
        assertThat(width.of("AB", true)).isEqualTo(12);
        assertThat(width.of("i", false)).isEqualTo(1);
        assertThat(width.of("​", true)).isZero();
        assertThat(width.of("z", false)).isEqualTo(GlyphAdvances.DEFAULT_ADVANCE);
    }

    @Test
    void theShippedTableLoads() {
        assertThat(new TextWidth(GlyphAdvances.defaultFont()).of("Hello", false))
                .isPositive();
    }

    @Test
    void overlappingAndBrokenRowsAreRefused() {
        assertThatThrownBy(() -> GlyphAdvances.parse(List.of("41 5a 5", "50 60 4")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> GlyphAdvances.parse(List.of("5a 41 5"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> GlyphAdvances.parse(List.of("41 5"))).isInstanceOf(IllegalArgumentException.class);
    }
}
