package com.company.hr.department.domain;

import static java.util.Objects.requireNonNull;

import com.company.hr.share.domain.AggregateRoot;
import com.company.hr.share.domain.DomainException;

public class Department extends AggregateRoot {

    private static final int NAME_MAX_LENGTH = 120;
    private static final int COST_CENTER_MAX_LENGTH = 30;

    private final DepartmentId id;
    private final String name;
    private final String costCenterCode;

    private Department(DepartmentId id, String name, String costCenterCode) {
        this.id = requireNonNull(id, "id é obrigatório");
        this.name = validName(name);
        this.costCenterCode = validCostCenter(costCenterCode);
    }

    public static Department create(DepartmentId id, String name, String costCenterCode) {
        return new Department(id, name, costCenterCode);
    }

    private static String validName(String name) {
        if (name == null || name.isBlank()) {
            throw new DomainException("DEPARTMENT_NAME_INVALID", "Nome é obrigatório");
        }
        var trimmed = name.trim();
        if (trimmed.length() > NAME_MAX_LENGTH) {
            throw new DomainException("DEPARTMENT_NAME_INVALID",
                    "Nome excede " + NAME_MAX_LENGTH + " caracteres");
        }
        return trimmed;
    }

    private static String validCostCenter(String costCenter) {
        if (costCenter == null || costCenter.isBlank()) {
            throw new DomainException("DEPARTMENT_COST_CENTER_INVALID", "Centro de custo é obrigatório");
        }
        var trimmed = costCenter.trim();
        if (trimmed.length() > COST_CENTER_MAX_LENGTH) {
            throw new DomainException("DEPARTMENT_COST_CENTER_INVALID",
                    "Centro de custo excede " + COST_CENTER_MAX_LENGTH + " caracteres");
        }
        return trimmed;
    }

    public DepartmentId id() { return id; }
    public String name() { return name; }
    public String costCenterCode() { return costCenterCode; }
}
