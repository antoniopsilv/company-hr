package com.company.hr.department.interfaces.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.hr.department.application.command.CreateDepartmentCommand;
import com.company.hr.department.application.usecase.CreateDepartmentUseCase;
import com.company.hr.share.interfaces.Locations;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/departments")
@Tag(name = "Departamentos")
public class DepartmentController {

    private final CreateDepartmentUseCase createDepartment;

    public DepartmentController(CreateDepartmentUseCase createDepartment) {
        this.createDepartment = createDepartment;
    }

    @PostMapping
    @Operation(summary = "Cria departamento", description = "201 com Location; 409 se o nome já existe")
    public ResponseEntity<Void> create(@Valid @RequestBody CreateDepartmentRequest request) {
        var id = createDepartment.execute(new CreateDepartmentCommand(request.name(), request.costCenterCode()));
        return ResponseEntity.created(Locations.of(id.value())).build();
    }
}
