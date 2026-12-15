package com.uxplima.motd.domain;

public sealed interface Rotation {

    record InOrder() implements Rotation {}

    record Shuffled() implements Rotation {}
}
