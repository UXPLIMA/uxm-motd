package com.uxplima.motd.domain;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.random.RandomGenerator;

public final class MotdPicker {

    private final RandomGenerator random;
    private final AtomicInteger cursor = new AtomicInteger();

    public MotdPicker(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    public MotdEntry pick(List<MotdEntry> entries, Rotation rotation) {
        Objects.requireNonNull(entries, "entries");
        Objects.requireNonNull(rotation, "rotation");
        if (entries.isEmpty()) {
            return MotdEntry.empty();
        }
        int index =
                switch (rotation) {
                    case Rotation.InOrder ignored -> Math.floorMod(cursor.getAndIncrement(), entries.size());
                    case Rotation.Shuffled ignored -> random.nextInt(entries.size());
                };
        return entries.get(index);
    }
}
