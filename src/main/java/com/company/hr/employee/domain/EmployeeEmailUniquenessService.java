package com.company.hr.employee.domain;

public class EmployeeEmailUniquenessService {

    private final EmployeeRepository repository;

    public EmployeeEmailUniquenessService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public void ensureUnique(Email email) {
        if (repository.existsByEmail(email)) {
            throw new EmailAlreadyInUseException(email);
        }
    }
}