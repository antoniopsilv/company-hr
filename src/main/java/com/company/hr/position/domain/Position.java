package com.company.hr.position.domain;

import static java.util.Objects.requireNonNull;

import com.company.hr.share.domain.AggregateRoot;
import com.company.hr.share.domain.DomainException;

public class Position extends AggregateRoot {

    private static final int TITLE_MAX_LENGTH = 120;

    private final PositionId id;
    private final String title;
    private final PositionLevel level;

    private Position(PositionId id, String title, PositionLevel level) {
        this.id = requireNonNull(id, "id é obrigatório");
        this.title = validTitle(title);
        this.level = requireNonNull(level, "level é obrigatório");
    }

    public static Position create(PositionId id, String title, PositionLevel level) {
        return new Position(id, title, level);
    }

    private static String validTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new DomainException("POSITION_TITLE_INVALID", "Título é obrigatório");
        }
        var trimmed = title.trim();
        if (trimmed.length() > TITLE_MAX_LENGTH) {
            throw new DomainException("POSITION_TITLE_INVALID",
                    "Título excede " + TITLE_MAX_LENGTH + " caracteres");
        }
        return trimmed;
    }

    public PositionId id() { return id; }
    public String title() { return title; }
    public PositionLevel level() { return level; }
}
