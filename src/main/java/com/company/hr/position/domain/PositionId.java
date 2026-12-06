package com.company.hr.position.domain;

import static java.util.Objects.requireNonNull;

import java.util.UUID;

public record PositionId(UUID value) {

    public PositionId {
        requireNonNull(value, "PositionId não pode ser nulo");
    }

    public static PositionId generate() {
        return new PositionId(UUID.randomUUID());
    }
}
