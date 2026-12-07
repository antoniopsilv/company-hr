package com.company.hr.position.domain;

import java.util.List;
import java.util.Optional;

public interface PositionRepository {
    void save(Position position);
    Optional<Position> findById(PositionId id);
    /**
     * Resolve cargos por título + nível; título sozinho não é único no schema (dois cargos podem
     * ter o mesmo título com níveis diferentes), por isso a combinação é exigida (REQ-16).
     * Pode devolver mais de um: o schema também não impede duplicatas do par título+nível.
     */
    List<Position> findAllByTitleAndLevel(String title, PositionLevel level);
    /** Busca em lote (sem N+1); usado para exibir título+nível do cargo em listas de colaboradores (REQ-17). */
    List<Position> findByIds(List<PositionId> ids);
}
