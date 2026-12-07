package com.company.hr.position.domain;

import java.util.Optional;

public interface PositionRepository {
    void save(Position position);
    Optional<Position> findById(PositionId id);
    /**
     * Resolve cargo por título + nível; título sozinho não é único no schema (dois cargos podem
     * ter o mesmo título com níveis diferentes), por isso a combinação é exigida (REQ-16).
     */
    Optional<Position> findByTitleAndLevel(String title, PositionLevel level);
}
