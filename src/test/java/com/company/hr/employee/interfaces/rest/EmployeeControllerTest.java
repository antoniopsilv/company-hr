package com.company.hr.employee.interfaces.rest;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.company.hr.employee.application.command.CreateEmployeeCommand;
import com.company.hr.employee.application.command.InactivateEmployeeCommand;
import com.company.hr.employee.application.exception.EmployeeNotFoundException;
import com.company.hr.employee.application.query.EmployeeView;
import com.company.hr.employee.application.query.ListEmployeesQuery;
import com.company.hr.employee.application.query.SearchEmployeesQuery;
import com.company.hr.employee.application.usecase.CreateEmployeeUseCase;
import com.company.hr.employee.application.usecase.InactivateEmployeeUseCase;
import com.company.hr.employee.application.usecase.ListEmployeesUseCase;
import com.company.hr.employee.application.usecase.SearchEmployeesUseCase;
import com.company.hr.employee.domain.EmailAlreadyInUseException;
import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.employee.domain.EmployeeStatus;
import com.company.hr.employee.infrastructure.config.EmployeeConfig;
import com.company.hr.share.application.ApplicationException;
import com.company.hr.share.domain.DomainException;
import com.company.hr.share.domain.InvalidPageException;
import com.company.hr.share.domain.PageResult;

@WebMvcTest(controllers = EmployeeController.class, excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE, classes = EmployeeConfig.class))
class EmployeeControllerTest {

    private static final Instant CREATED = Instant.parse("2026-01-10T12:00:00Z");

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CreateEmployeeUseCase createEmployee;

    @MockitoBean
    private InactivateEmployeeUseCase inactivateEmployee;

    @MockitoBean
    private ListEmployeesUseCase listEmployees;

    @MockitoBean
    private SearchEmployeesUseCase searchEmployees;

    private final UUID departmentId = UUID.randomUUID();
    private final UUID positionId = UUID.randomUUID();

    @Test
    @DisplayName("REQ-03: Given corpo válido, When POST /api/v1/employees, Then 201 com Location")
    void createsEmployee() throws Exception {
        var id = EmployeeId.generate();
        var command = new CreateEmployeeCommand("Ana Souza", "ana@example.com", departmentId, positionId);
        when(createEmployee.execute(command)).thenReturn(id);

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON).content(body("ana@example.com")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/employees/" + id.value())));

        verify(createEmployee).execute(command);
    }

    @Test
    @DisplayName("AC-08: Given campos obrigatórios ausentes, When POST, Then 400 ProblemDetail listando os campos")
    void missingFieldsAreBadRequest() throws Exception {
        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors.length()").value(2));

        verifyNoInteractions(createEmployee);
    }

    @Test
    @DisplayName("AC-08: Given departmentId que não é UUID, When POST, Then 400 ProblemDetail")
    void invalidUuidInBodyIsBadRequest() throws Exception {
        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"a@example.com\",\"departmentId\":\"xx\",\"positionId\":\""
                                + positionId + "\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("AC-02: Given e-mail já cadastrado, When POST, Then 409 com EMPLOYEE_EMAIL_ALREADY_IN_USE")
    void duplicateEmailIsConflict() throws Exception {
        when(createEmployee.execute(any())).thenThrow(new EmailAlreadyInUseException(new Email("ana@example.com")));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON).content(body("ana@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMPLOYEE_EMAIL_ALREADY_IN_USE"));
    }

    @Test
    @DisplayName("AC-02/AC-10: Given department inexistente ou e-mail inválido, When POST, Then 422 com o código do domínio")
    void domainViolationIsUnprocessable() throws Exception {
        when(createEmployee.execute(any())).thenThrow(new DomainException("DEPARTMENT_NOT_FOUND", "Departamento inexistente"));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON).content(body("ana@example.com")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("DEPARTMENT_NOT_FOUND"));
    }

    @Test
    @DisplayName("REQ-16: Given departmentName e positionTitle+positionLevel no lugar dos ids, When POST, Then 201 com Location")
    void createsEmployeeByDepartmentAndPositionName() throws Exception {
        var id = EmployeeId.generate();
        when(createEmployee.execute(any())).thenReturn(id);

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON).content(
                        "{\"name\":\"Ana Souza\",\"email\":\"ana@example.com\",\"departmentName\":\"RH\","
                                + "\"positionTitle\":\"Analista\",\"positionLevel\":\"PLENO\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/employees/" + id.value())));

        verify(createEmployee).execute(new CreateEmployeeCommand("Ana Souza", "ana@example.com",
                null, "RH", null, "Analista", "PLENO"));
    }

    @Test
    @DisplayName("REQ-16: Given nem departmentId nem departmentName, When POST, Then 400 DEPARTMENT_REFERENCE_REQUIRED")
    void missingDepartmentReferenceIsBadRequest() throws Exception {
        when(createEmployee.execute(any())).thenThrow(new ApplicationException(
                CreateEmployeeUseCase.DEPARTMENT_REFERENCE_REQUIRED, "Informe departmentId ou departmentName"));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON).content(
                        "{\"name\":\"Ana Souza\",\"email\":\"ana@example.com\",\"positionId\":\"" + positionId + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(CreateEmployeeUseCase.DEPARTMENT_REFERENCE_REQUIRED));
    }

    @Test
    @DisplayName("REQ-16: Given positionTitle sem positionLevel, When POST, Then 400 POSITION_LEVEL_REQUIRED")
    void positionTitleWithoutLevelIsBadRequest() throws Exception {
        when(createEmployee.execute(any())).thenThrow(new ApplicationException(
                CreateEmployeeUseCase.POSITION_LEVEL_REQUIRED, "positionLevel é obrigatório"));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON).content(
                        "{\"name\":\"Ana Souza\",\"email\":\"ana@example.com\",\"departmentId\":\"" + departmentId
                                + "\",\"positionTitle\":\"Analista\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(CreateEmployeeUseCase.POSITION_LEVEL_REQUIRED));
    }

    @Test
    @DisplayName("REQ-04: Given página existente, When GET /api/v1/employees?page=0&size=2, Then 200 com content, page, size e totalElements")
    void listsEmployeesPaged() throws Exception {
        var employee = employee("Ana Souza", "ana@example.com");
        when(listEmployees.execute(new ListEmployeesQuery(0, 2)))
                .thenReturn(new PageResult<>(List.of(employee), 0, 2, 5L));

        mvc.perform(get("/api/v1/employees").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.content[0].id").value(employee.id().toString()))
                .andExpect(jsonPath("$.content[0].email").value("ana@example.com"))
                .andExpect(jsonPath("$.content[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$.content[0].createdAt").value("2026-01-10T12:00:00Z"))
                .andExpect(jsonPath("$.content[0].departmentId").value(departmentId.toString()))
                .andExpect(jsonPath("$.content[0].departmentName").value("RH"))
                .andExpect(jsonPath("$.content[0].positionId").value(positionId.toString()))
                .andExpect(jsonPath("$.content[0].positionTitle").value("Analista"))
                .andExpect(jsonPath("$.content[0].positionLevel").value("PLENO"));
    }

    @Test
    @DisplayName("REQ-04: Given GET sem parâmetros, When listado, Then usa página 0 e tamanho 20")
    void listUsesDefaults() throws Exception {
        when(listEmployees.execute(new ListEmployeesQuery(0, 20)))
                .thenReturn(new PageResult<>(List.of(), 0, 20, 0L));

        mvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    @DisplayName("REQ-04: Given tamanho de página inválido, When GET, Then 400")
    void invalidPageSizeIsBadRequest() throws Exception {
        when(listEmployees.execute(any())).thenThrow(new InvalidPageException("PAGE_SIZE_INVALID", "Tamanho inválido"));

        mvc.perform(get("/api/v1/employees").param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PAGE_SIZE_INVALID"));
    }

    @Test
    @DisplayName("REQ-05: Given departamento com colaboradores, When GET /search?department=RH, Then 200 com a lista")
    void searchesByDepartment() throws Exception {
        when(searchEmployees.execute(new SearchEmployeesQuery("RH")))
                .thenReturn(List.of(employee("Ana Souza", "ana@example.com")));

        mvc.perform(get("/api/v1/employees/search").param("department", "RH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Ana Souza"))
                .andExpect(jsonPath("$[0].departmentName").value("RH"))
                .andExpect(jsonPath("$[0].positionTitle").value("Analista"))
                .andExpect(jsonPath("$[0].positionLevel").value("PLENO"));
    }

    @Test
    @DisplayName("AC-04: Given departamento sem colaboradores, When GET /search, Then 200 com lista vazia")
    void searchWithoutResultsIsEmptyList() throws Exception {
        when(searchEmployees.execute(new SearchEmployeesQuery("Jurídico"))).thenReturn(List.of());

        mvc.perform(get("/api/v1/employees/search").param("department", "Jurídico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("AC-11: Given GET /search sem department, When chamado, Then 400 DEPARTMENT_FILTER_REQUIRED")
    void searchWithoutDepartmentIsBadRequest() throws Exception {
        when(searchEmployees.execute(new SearchEmployeesQuery(null)))
                .thenThrow(new ApplicationException("DEPARTMENT_FILTER_REQUIRED", "Parâmetro 'department' é obrigatório"));

        mvc.perform(get("/api/v1/employees/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DEPARTMENT_FILTER_REQUIRED"));
    }

    @Test
    @DisplayName("REQ-06: Given colaborador existente, When DELETE /api/v1/employees/{id}, Then 204 sem corpo")
    void inactivatesEmployee() throws Exception {
        var id = UUID.randomUUID();

        mvc.perform(delete("/api/v1/employees/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(inactivateEmployee).execute(new InactivateEmployeeCommand(id));
    }

    @Test
    @DisplayName("AC-03: Given id inexistente, When DELETE, Then 404 EMPLOYEE_NOT_FOUND")
    void unknownEmployeeIsNotFound() throws Exception {
        var id = UUID.randomUUID();
        org.mockito.Mockito.doThrow(new EmployeeNotFoundException(new EmployeeId(id)))
                .when(inactivateEmployee).execute(new InactivateEmployeeCommand(id));

        mvc.perform(delete("/api/v1/employees/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("EMPLOYEE_NOT_FOUND"));
    }

    @Test
    @DisplayName("AC-08: Given id que não é UUID, When DELETE, Then 400")
    void invalidIdIsBadRequest() throws Exception {
        mvc.perform(delete("/api/v1/employees/{id}", "nao-e-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inactivateEmployee);
    }

    @Test
    @DisplayName("Erro inesperado: Given exceção não prevista, When chamado, Then 500 ProblemDetail sem vazar a mensagem interna")
    void unexpectedErrorIsInternalServerErrorWithoutLeak() throws Exception {
        when(listEmployees.execute(any())).thenThrow(new IllegalStateException("segredo interno: jdbc://prod"));

        mvc.perform(get("/api/v1/employees"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(content().string(not(containsString("segredo interno"))));
    }

    private String body(String email) {
        return "{\"name\":\"Ana Souza\",\"email\":\"" + email + "\",\"departmentId\":\"" + departmentId
                + "\",\"positionId\":\"" + positionId + "\"}";
    }

    private EmployeeView employee(String name, String email) {
        return new EmployeeView(UUID.randomUUID(), name, email, departmentId, "RH",
                positionId, "Analista", "PLENO", EmployeeStatus.ACTIVE, CREATED);
    }
}
