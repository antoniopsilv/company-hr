package com.company.hr.employee.domain;

import com.company.hr.share.domain.ConflictException;

public class EmailAlreadyInUseException extends ConflictException {

    public static final String CODE = "EMPLOYEE_EMAIL_ALREADY_IN_USE";

    public EmailAlreadyInUseException(Email email) {
        super(CODE, "Já existe um colaborador com o email " + email.value());
    }
}