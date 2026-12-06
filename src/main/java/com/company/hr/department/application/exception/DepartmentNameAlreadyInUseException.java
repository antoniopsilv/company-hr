package com.company.hr.department.application.exception;

import com.company.hr.share.domain.ConflictException;

public class DepartmentNameAlreadyInUseException extends ConflictException {

    public static final String CODE = "DEPARTMENT_NAME_ALREADY_IN_USE";

    public DepartmentNameAlreadyInUseException(String name) {
        super(CODE, "Já existe um departamento com o nome " + name);
    }
}