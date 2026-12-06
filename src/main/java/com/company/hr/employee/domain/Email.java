package com.company.hr.employee.domain;

import java.util.Locale;
import java.util.regex.Pattern;

import com.company.hr.share.domain.DomainException;

public record Email(String value) {

    private static final Pattern FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int MAX_LENGTH = 180; 

    public Email {
        if (value == null || value.isBlank()) {
            throw new DomainException("Email é obrigatório");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (value.length() > MAX_LENGTH || !FORMAT.matcher(value).matches()) {
            throw new DomainException("Email inválido: " + value);
        }
    }
}