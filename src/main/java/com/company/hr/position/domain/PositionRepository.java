package com.company.hr.position.domain;

import java.util.Optional;

public interface PositionRepository {
    void save(Position position);
    Optional<Position> findById(PositionId id);
}
