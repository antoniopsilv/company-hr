package com.company.hr.employee.application.exception;

import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.share.application.ApplicationException;

public class EmployeeNotFoundException extends ApplicationException {

    public static final String CODE = "EMPLOYEE_NOT_FOUND";

    public EmployeeNotFoundException(EmployeeId id) {
        super(CODE, "Colaborador não encontrado: " + id.value());
    }
}