package com.uxplima.motd.domain;

public record PlayerCount(int online, int max) {

    public PlayerCount {
        if (online < 0) {
            throw new IllegalArgumentException("an online count cannot be negative, got: " + online);
        }
        if (max < 0) {
            throw new IllegalArgumentException("a maximum cannot be negative, got: " + max);
        }
    }
}
