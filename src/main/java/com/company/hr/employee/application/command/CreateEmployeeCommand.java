package com.company.hr.employee.application.command;

import java.util.UUID;

/**
 * {@code departmentId}/{@code positionId} e {@code departmentName}/({@code positionTitle}+
 * {@code positionLevel}) são formas alternativas de referenciar department/position (REQ-16):
 * se o id vier preenchido, tem prioridade; senão resolve pelo nome. Aditivo: quem já envia só o
 * id mantém o comportamento anterior (REQ-03) sem nenhuma mudança.
 */
public record CreateEmployeeCommand(String name, String email,
                                     UUID departmentId, String departmentName,
                                     UUID positionId, String positionTitle, String positionLevel) {

    /** Conveniência para quem só usa ids (compatibilidade com chamadas anteriores a REQ-16). */
    public CreateEmployeeCommand(String name, String email, UUID departmentId, UUID positionId) {
        this(name, email, departmentId, null, positionId, null, null);
    }
}