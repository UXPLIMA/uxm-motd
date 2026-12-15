package com.uxplima.motd.domain;

import java.util.Objects;

public final class PlayerCounts {

    private PlayerCounts() {}

    public static PlayerCount shown(int realOnline, int realMaximum, PlayerCountMode mode, int offset) {
        Objects.requireNonNull(mode, "mode");
        int online = Math.max(0, realOnline + offset);
        int maximum =
                switch (mode) {
                    case PlayerCountMode.Real ignored -> realMaximum;
                    case PlayerCountMode.Fixed fixed -> fixed.maximum();
                    case PlayerCountMode.JustOneMore ignored -> online + 1;
                };
        return new PlayerCount(online, maximum);
    }
}
