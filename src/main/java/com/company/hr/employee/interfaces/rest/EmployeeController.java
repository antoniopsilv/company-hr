package com.company.hr.employee.interfaces.rest;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.company.hr.employee.application.command.CreateEmployeeCommand;
import com.company.hr.employee.application.command.InactivateEmployeeCommand;
import com.company.hr.employee.application.query.ListEmployeesQuery;
import com.company.hr.employee.application.query.SearchEmployeesQuery;
import com.company.hr.employee.application.usecase.CreateEmployeeUseCase;
import com.company.hr.employee.application.usecase.InactivateEmployeeUseCase;
import com.company.hr.employee.application.usecase.ListEmployeesUseCase;
import com.company.hr.employee.application.usecase.SearchEmployeesUseCase;
import com.company.hr.share.interfaces.Locations;
import com.company.hr.share.interfaces.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Só converte DTO <-> comando/consulta; sem regra de negócio. */
@RestController
@RequestMapping("/api/v1/employees")
@Tag(name = "Colaboradores")
public class EmployeeController {

    private final CreateEmployeeUseCase createEmployee;
    private final InactivateEmployeeUseCase inactivateEmployee;
    private final ListEmployeesUseCase listEmployees;
    private final SearchEmployeesUseCase searchEmployees;

    public EmployeeController(CreateEmployeeUseCase createEmployee,
                              InactivateEmployeeUseCase inactivateEmployee,
                              ListEmployeesUseCase listEmployees,
                              SearchEmployeesUseCase searchEmployees) {
        this.createEmployee = createEmployee;
        this.inactivateEmployee = inactivateEmployee;
        this.listEmployees = listEmployees;
        this.searchEmployees = searchEmployees;
    }

    @PostMapping
    @Operation(summary = "Cria colaborador",
            description = "201 com Location; 409 e-mail já usado; 422 department/position inexistente ou e-mail "
                    + "inválido; 400 se faltar o par id/nome de department ou position. "
                    + "departmentId/positionId OU, alternativamente (REQ-16), departmentName e "
                    + "positionTitle+positionLevel (id tem prioridade quando ambos vierem)")
    public ResponseEntity<Void> create(@Valid @RequestBody CreateEmployeeRequest request) {
        var id = createEmployee.execute(new CreateEmployeeCommand(
                request.name(), request.email(),
                request.departmentId(), request.departmentName(),
                request.positionId(), request.positionTitle(), request.positionLevel()));
        return ResponseEntity.created(Locations.of(id.value())).build();
    }

    @GetMapping
    @Operation(summary = "Lista colaboradores com paginação (base zero; size de 1 a 100)")
    public PageResponse<EmployeeResponse> list(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listEmployees.execute(new ListEmployeesQuery(page, size)), EmployeeResponse::from);
    }

    @GetMapping("/search")
    @Operation(summary = "Busca colaboradores pelo nome do departamento",
            description = "Lista vazia se não houver colaboradores; 400 sem o parâmetro department")
    public List<EmployeeResponse> search(@RequestParam(required = false) String department) {
        return searchEmployees.execute(new SearchEmployeesQuery(department)).stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Inativa o colaborador (soft delete)",
            description = "204; já inativo também devolve 204 sem novo evento; 404 se não existe")
    public ResponseEntity<Void> inactivate(@PathVariable UUID id) {
        inactivateEmployee.execute(new InactivateEmployeeCommand(id));
        return ResponseEntity.noContent().build();
    }
}
