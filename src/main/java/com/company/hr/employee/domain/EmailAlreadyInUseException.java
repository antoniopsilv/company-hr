package com.company.hr.employee.domain;

import com.company.hr.share.domain.DomainException;

public class EmailAlreadyInUseException extends DomainException {

    public static final String CODE = "EMPLOYEE_EMAIL_ALREADY_IN_USE";

    public EmailAlreadyInUseException(Email email) {
        super(CODE, "Já existe um colaborador com o email " + email.value());
    }
}