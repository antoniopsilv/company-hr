package com.company.hr.position.infrastructure.persistence;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.company.hr.position.domain.PositionLevel;

public interface PositionJpaRepository extends JpaRepository<PositionJpaEntity, UUID> {
    List<PositionJpaEntity> findAllByTitleAndLevel(String title, PositionLevel level);
}
