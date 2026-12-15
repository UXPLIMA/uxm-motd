package com.uxplima.motd.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.motd.domain.PlayerCount;

public record PingView(
        List<String> descriptionLines,
        PlayerCount players,
        List<String> hoverLines,
        Optional<String> versionText,
        boolean forceProtocolMismatch,
        String iconFile) {

    public PingView {
        Objects.requireNonNull(players, "players");
        Objects.requireNonNull(versionText, "versionText");
        Objects.requireNonNull(iconFile, "iconFile");
        descriptionLines = List.copyOf(Objects.requireNonNull(descriptionLines, "descriptionLines"));
        hoverLines = List.copyOf(Objects.requireNonNull(hoverLines, "hoverLines"));
    }
}
