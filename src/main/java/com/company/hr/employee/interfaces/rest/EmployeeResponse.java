package com.company.hr.employee.interfaces.rest;

import java.time.Instant;
import java.util.UUID;

import com.company.hr.employee.application.query.EmployeeView;

/**
 * {@code departmentId}/{@code positionId} continuam presentes (compatibilidade); REQ-17
 * acrescenta {@code departmentName}/{@code positionTitle}/{@code positionLevel} já resolvidos,
 * para quem quiser exibir o nome em vez do id sem uma chamada extra.
 */
public record EmployeeResponse(UUID id, String name, String email,
                               UUID departmentId, String departmentName,
                               UUID positionId, String positionTitle, String positionLevel,
                               String status, Instant createdAt) {

    static EmployeeResponse from(EmployeeView view) {
        return new EmployeeResponse(view.id(), view.name(), view.email(),
                view.departmentId(), view.departmentName(),
                view.positionId(), view.positionTitle(), view.positionLevel(),
                view.status().name(), view.createdAt());
    }
}
