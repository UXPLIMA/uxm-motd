package com.uxplima.motd.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PlayerCountsTest {

    @Test
    void realModeShowsTheServerMaximumAndTheOffsetOnline() {
        assertThat(PlayerCounts.shown(10, 100, new PlayerCountMode.Real(), 5)).isEqualTo(new PlayerCount(15, 100));
    }

    @Test
    void fixedModeShowsTheConfiguredMaximum() {
        assertThat(PlayerCounts.shown(3, 100, new PlayerCountMode.Fixed(500), 0))
                .isEqualTo(new PlayerCount(3, 500));
    }

    @Test
    void justOneMoreShowsOneSlotAboveTheShownOnline() {
        assertThat(PlayerCounts.shown(7, 100, new PlayerCountMode.JustOneMore(), 2))
                .isEqualTo(new PlayerCount(9, 10));
    }

    @Test
    void aNegativeOffsetNeverShowsANegativeCount() {
        assertThat(PlayerCounts.shown(2, 100, new PlayerCountMode.JustOneMore(), -5))
                .isEqualTo(new PlayerCount(0, 1));
    }

    @Test
    void aFixedMaximumCannotBeNegative() {
        assertThatThrownBy(() -> new PlayerCountMode.Fixed(-1)).isInstanceOf(IllegalArgumentException.class);
    }
}
