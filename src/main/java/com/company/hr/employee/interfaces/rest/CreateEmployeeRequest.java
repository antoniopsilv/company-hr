package com.company.hr.employee.interfaces.rest;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * {@code departmentId}/{@code positionId} continuam funcionando como antes (REQ-03).
 * Alternativa aditiva (REQ-16): {@code departmentName} sozinho (nome é único), ou
 * {@code positionTitle} + {@code positionLevel} juntos (título sozinho não é único).
 * Se o id vier preenchido, ele tem prioridade sobre o nome.
 */
public record CreateEmployeeRequest(
        @NotBlank String name,
        @NotBlank String email,
        @Schema(description = "Alternativa: departmentName") UUID departmentId,
        @Schema(description = "Alternativa a departmentId; nome do departamento (único)") String departmentName,
        @Schema(description = "Alternativa: positionTitle + positionLevel") UUID positionId,
        @Schema(description = "Alternativa a positionId; usar sempre com positionLevel") String positionTitle,
        @Schema(description = "Obrigatório junto de positionTitle: JUNIOR, PLENO ou SENIOR") String positionLevel) {
}
