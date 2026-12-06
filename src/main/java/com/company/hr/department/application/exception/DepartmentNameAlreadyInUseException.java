package com.company.hr.department.application.exception;

import com.company.hr.share.application.ApplicationException;

public class DepartmentNameAlreadyInUseException extends ApplicationException {

    public static final String CODE = "DEPARTMENT_NAME_ALREADY_IN_USE";

    public DepartmentNameAlreadyInUseException(String name) {
        super(CODE, "Já existe um departamento com o nome " + name);
    }
}
