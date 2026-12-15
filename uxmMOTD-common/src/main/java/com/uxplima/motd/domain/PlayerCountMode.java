package com.uxplima.motd.domain;

public sealed interface PlayerCountMode {

    record Real() implements PlayerCountMode {}

    record Fixed(int maximum) implements PlayerCountMode {
        public Fixed {
            if (maximum < 0) {
                throw new IllegalArgumentException("a fixed maximum cannot be negative, got: " + maximum);
            }
        }
    }

    record JustOneMore() implements PlayerCountMode {}
}
