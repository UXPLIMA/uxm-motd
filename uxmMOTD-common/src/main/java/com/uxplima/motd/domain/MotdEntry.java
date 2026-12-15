package com.uxplima.motd.domain;

import java.util.Objects;

public record MotdEntry(String firstLine, String secondLine, String icon) {

    public MotdEntry {
        Objects.requireNonNull(firstLine, "firstLine");
        Objects.requireNonNull(secondLine, "secondLine");
        Objects.requireNonNull(icon, "icon");
    }

    public MotdEntry(String firstLine, String secondLine) {
        this(firstLine, secondLine, "");
    }

    public static MotdEntry empty() {
        return new MotdEntry("", "");
    }

    public boolean hasIcon() {
        return !icon.isBlank();
    }
}
