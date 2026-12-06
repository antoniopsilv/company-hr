package com.company.hr.position.infrastructure.persistence;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.company.hr.position.domain.PositionLevel;

/** Entidade JPA: separada do agregado {@code Position}; mapeada pelo adapter. */
@Entity
@Table(name = "position")
class PositionJpaEntity {

    @Id
    private UUID id;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "level", nullable = false, length = 30)
    private PositionLevel level;

    protected PositionJpaEntity() {
    }

    PositionJpaEntity(UUID id, String title, PositionLevel level) {
        this.id = id;
        this.title = title;
        this.level = level;
    }

    UUID getId() { return id; }
    String getTitle() { return title; }
    PositionLevel getLevel() { return level; }
}
