package com.company.hr.position.domain;

import java.util.Locale;

import com.company.hr.share.domain.DomainException;

public enum PositionLevel {
    JUNIOR, PLENO, SENIOR;

    /** Interpreta o nível vindo de fora (API/comando), ignorando espaços e diferença de caixa. */
    public static PositionLevel parse(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainException("POSITION_LEVEL_INVALID", "Nível é obrigatório");
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new DomainException("POSITION_LEVEL_INVALID", "Nível inválido: " + value.trim());
        }
    }
}
