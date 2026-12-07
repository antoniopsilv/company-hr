package com.company.hr.position.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.company.hr.position.domain.PositionLevel;

public interface PositionJpaRepository extends JpaRepository<PositionJpaEntity, UUID> {
    Optional<PositionJpaEntity> findByTitleAndLevel(String title, PositionLevel level);
}
