package com.uxplima.motd.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

class MotdPickerTest {

    private static final MotdEntry FIRST = new MotdEntry("first", "");
    private static final MotdEntry SECOND = new MotdEntry("second", "");
    private static final MotdEntry THIRD = new MotdEntry("third", "");

    @Test
    void inOrderWalksTheListAndStartsAgain() {
        MotdPicker picker = new MotdPicker(new SplittableRandom(1));
        List<MotdEntry> entries = List.of(FIRST, SECOND, THIRD);

        assertThat(List.of(
                        picker.pick(entries, new Rotation.InOrder()),
                        picker.pick(entries, new Rotation.InOrder()),
                        picker.pick(entries, new Rotation.InOrder()),
                        picker.pick(entries, new Rotation.InOrder())))
                .containsExactly(FIRST, SECOND, THIRD, FIRST);
    }

    @Test
    void shuffledOnlyPicksFromTheList() {
        MotdPicker picker = new MotdPicker(new SplittableRandom(7));
        List<MotdEntry> entries = List.of(FIRST, SECOND, THIRD);

        for (int round = 0; round < 50; round++) {
            assertThat(picker.pick(entries, new Rotation.Shuffled())).isIn(entries);
        }
    }

    @Test
    void anEmptyListGivesTheEmptyEntry() {
        MotdPicker picker = new MotdPicker(new SplittableRandom(1));

        assertThat(picker.pick(List.of(), new Rotation.InOrder())).isEqualTo(MotdEntry.empty());
        assertThat(picker.pick(List.of(), new Rotation.Shuffled())).isEqualTo(MotdEntry.empty());
    }
}
