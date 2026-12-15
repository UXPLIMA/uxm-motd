package com.uxplima.motd.adapter.outbound.render;

import static org.assertj.core.api.Assertions.assertThat;

import com.uxplima.motd.domain.font.GlyphAdvances;
import com.uxplima.motd.domain.font.TextWidth;
import org.junit.jupiter.api.Test;

class MotdRendererTest {

    private final MotdRenderer renderer =
            new MotdRenderer(new ComponentWidth(new TextWidth(GlyphAdvances.defaultFont())));

    @Test
    void aHoverLineCarriesNamedColoursAClientCanRead() {
        String line = renderer.legacyLine("<#DDE8F0>ds.uxm.net");

        assertThat(line).doesNotContain("§x").doesNotStartWith("§0").endsWith("ds.uxm.net");
    }

    @Test
    void aNamedColourKeepsItsCode() {
        assertThat(renderer.legacyLine("<green>Lobby hub")).isEqualTo("§aLobby hub");
    }
}
