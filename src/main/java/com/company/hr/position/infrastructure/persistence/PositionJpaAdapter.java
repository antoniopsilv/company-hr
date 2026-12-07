package com.company.hr.position.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.company.hr.position.domain.Position;
import com.company.hr.position.domain.PositionId;
import com.company.hr.position.domain.PositionLevel;
import com.company.hr.position.domain.PositionRepository;

/** Adapter de saída: implementa a porta de domínio com Spring Data JPA. */
@Repository
public class PositionJpaAdapter implements PositionRepository {

    private final PositionJpaRepository jpa;

    public PositionJpaAdapter(PositionJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(Position position) {
        jpa.saveAndFlush(toEntity(position));
    }

    @Override
    public Optional<Position> findById(PositionId id) {
        return jpa.findById(id.value()).map(PositionJpaAdapter::toDomain);
    }

    @Override
    public List<Position> findAllByTitleAndLevel(String title, PositionLevel level) {
        return jpa.findAllByTitleAndLevel(title, level).stream().map(PositionJpaAdapter::toDomain).toList();
    }

    @Override
    public List<Position> findByIds(List<PositionId> ids) {
        var rawIds = ids.stream().map(PositionId::value).toList();
        return jpa.findAllById(rawIds).stream().map(PositionJpaAdapter::toDomain).toList();
    }

    private static PositionJpaEntity toEntity(Position position) {
        return new PositionJpaEntity(position.id().value(), position.title(), position.level());
    }

    private static Position toDomain(PositionJpaEntity entity) {
        return Position.create(new PositionId(entity.getId()), entity.getTitle(), entity.getLevel());
    }
}
