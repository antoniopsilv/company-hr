package com.company.hr.employee.application.query;

import java.time.Instant;
import java.util.UUID;

import com.company.hr.employee.domain.EmployeeStatus;

/**
 * Projeção de leitura para listar/buscar colaboradores (REQ-17): enriquece o colaborador com o
 * nome do departamento e o título+nível do cargo, resolvidos no use case a partir dos ids. Não é
 * um agregado nem é persistida; os ids continuam presentes (aditivo) para quem já consome só eles.
 * {@code departmentName}/{@code positionTitle}/{@code positionLevel} vêm {@code null} apenas no
 * caso (não esperado em operação normal) de o id referenciado ter sido removido depois da criação.
 */
public record EmployeeView(UUID id, String name, String email,
                           UUID departmentId, String departmentName,
                           UUID positionId, String positionTitle, String positionLevel,
                           EmployeeStatus status, Instant createdAt) {
}
