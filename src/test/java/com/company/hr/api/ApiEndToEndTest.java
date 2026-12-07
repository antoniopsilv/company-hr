package com.company.hr.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import com.company.hr.support.PostgresTestConfig;

/** HTTP ponta a ponta com PostgreSQL real: controllers, casos de uso, JPA, outbox e ProblemDetail. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(PostgresTestConfig.class)
class ApiEndToEndTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void cleanUp() {
        jdbc.update("delete from outbox_event");
        jdbc.update("delete from employee");
        jdbc.update("delete from position");
        jdbc.update("delete from department");
    }

    @Test
    @DisplayName("REQ-01/02/03: Given dados válidos, When cria departamento, cargo e colaborador, Then 201 com Location e e-mail normalizado")
    void createsResources() throws Exception {
        var departmentId = createDepartment("RH");
        var positionId = createPosition();
        var employeeId = createEmployee("Ana.Souza@Example.com", departmentId, positionId);

        mvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(employeeId))
                .andExpect(jsonPath("$.content[0].email").value("ana.souza@example.com"))
                .andExpect(jsonPath("$.content[0].status").value("ACTIVE"));
        assertThat(outboxCount("EmployeeCreated")).isEqualTo(1);
    }

    @Test
    @DisplayName("AC-01/AC-02/AC-10: Given duplicidades e referências inexistentes, When cria, Then 409 e 422 com ProblemDetail")
    void mapsConflictAndBusinessErrors() throws Exception {
        var departmentId = createDepartment("RH");
        var positionId = createPosition();
        createEmployee("ana@example.com", departmentId, positionId);

        mvc.perform(post("/api/v1/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"RH\",\"costCenterCode\":\"CC-2\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DEPARTMENT_NAME_ALREADY_IN_USE"));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("ANA@example.com", departmentId, positionId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMPLOYEE_EMAIL_ALREADY_IN_USE"));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("outra@example.com", UUID.randomUUID().toString(), positionId)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("DEPARTMENT_NOT_FOUND"));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("nao-e-email", departmentId, positionId)))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("REQ-04/05, AC-04, AC-11: Given colaboradores, When lista e busca, Then paginação, filtro, lista vazia e 400 sem department")
    void listsAndSearches() throws Exception {
        var rh = createDepartment("RH");
        createDepartment("Financeiro");
        var positionId = createPosition();
        createEmployee("ana@example.com", rh, positionId);
        createEmployee("bruno@example.com", rh, positionId);

        mvc.perform(get("/api/v1/employees").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2));

        mvc.perform(get("/api/v1/employees/search").param("department", "RH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mvc.perform(get("/api/v1/employees/search").param("department", "Financeiro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mvc.perform(get("/api/v1/employees/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DEPARTMENT_FILTER_REQUIRED"));

        mvc.perform(get("/api/v1/employees").param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("REQ-06/AC-03: Given colaborador ativo, When DELETE duas vezes, Then 204 nas duas, INACTIVE e um único evento; id inexistente 404")
    void inactivatesIdempotently() throws Exception {
        var departmentId = createDepartment("RH");
        var employeeId = createEmployee("ana@example.com", departmentId, createPosition());

        mvc.perform(delete("/api/v1/employees/{id}", employeeId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/v1/employees/{id}", employeeId)).andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/employees"))
                .andExpect(jsonPath("$.content[0].status").value("INACTIVE"));
        assertThat(outboxCount("EmployeeStatusChanged")).isEqualTo(1);

        mvc.perform(delete("/api/v1/employees/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EMPLOYEE_NOT_FOUND"));
    }

    @Test
    @DisplayName("DoD: Given a aplicação no ar, When consulta /v3/api-docs, Then o OpenAPI expõe os caminhos sob /api/v1")
    void openApiExposesVersionedPaths() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/v1/employees")))
                .andExpect(content().string(containsString("/api/v1/departments")))
                .andExpect(content().string(containsString("/api/v1/positions")));
    }

    @Test
    @DisplayName("REQ-16/17, AC-12/13/14: Given referências por nome, When cria e lista, Then 201, campos resolvidos e 422/400 específicos")
    void createsByNameAndResolvesReferences() throws Exception {
        createDepartment("RH");
        createPosition();

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana Souza\",\"email\":\"ana@example.com\","
                                + "\"departmentName\":\"RH\",\"positionTitle\":\"Analista de RH\","
                                + "\"positionLevel\":\"pleno\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));

        mvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].departmentName").value("RH"))
                .andExpect(jsonPath("$.content[0].positionTitle").value("Analista de RH"))
                .andExpect(jsonPath("$.content[0].positionLevel").value("PLENO"))
                .andExpect(jsonPath("$.content[0].departmentId").isNotEmpty())
                .andExpect(jsonPath("$.content[0].positionId").isNotEmpty());

        mvc.perform(get("/api/v1/employees/search").param("department", "RH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].departmentName").value("RH"))
                .andExpect(jsonPath("$[0].positionTitle").value("Analista de RH"))
                .andExpect(jsonPath("$[0].positionLevel").value("PLENO"));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(namedJson("bruno@example.com", "Inexistente", "Analista de RH", "pleno")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("DEPARTMENT_NOT_FOUND"));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(namedJson("bruno@example.com", "RH", "Inexistente", "senior")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("POSITION_NOT_FOUND"));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bruno\",\"email\":\"bruno@example.com\","
                                + "\"positionTitle\":\"Analista de RH\",\"positionLevel\":\"pleno\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DEPARTMENT_REFERENCE_REQUIRED"));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bruno\",\"email\":\"bruno@example.com\","
                                + "\"departmentName\":\"RH\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("POSITION_REFERENCE_REQUIRED"));

        mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bruno\",\"email\":\"bruno@example.com\","
                                + "\"departmentName\":\"RH\",\"positionTitle\":\"Analista de RH\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("POSITION_LEVEL_REQUIRED"));
    }

    private String createDepartment(String name) throws Exception {
        return postCreated("/api/v1/departments",
                "{\"name\":\"" + name + "\",\"costCenterCode\":\"CC-100\"}");
    }

    private String createPosition() throws Exception {
        return postCreated("/api/v1/positions", "{\"title\":\"Analista de RH\",\"level\":\"pleno\"}");
    }

    private String createEmployee(String email, String departmentId, String positionId) throws Exception {
        return postCreated("/api/v1/employees", employeeJson(email, departmentId, positionId));
    }

    private String postCreated(String url, String json) throws Exception {
        var location = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getHeader("Location");
        assertThat(location).contains(url + "/");
        return location.substring(location.lastIndexOf('/') + 1);
    }

    private static String employeeJson(String email, String departmentId, String positionId) {
        return "{\"name\":\"Ana Souza\",\"email\":\"" + email + "\",\"departmentId\":\"" + departmentId
                + "\",\"positionId\":\"" + positionId + "\"}";
    }

    private static String namedJson(String email, String departmentName, String positionTitle, String positionLevel) {
        return "{\"name\":\"Bruno Lima\",\"email\":\"" + email + "\",\"departmentName\":\"" + departmentName
                + "\",\"positionTitle\":\"" + positionTitle + "\",\"positionLevel\":\"" + positionLevel + "\"}";
    }

    private int outboxCount(String eventType) {
        return jdbc.queryForObject("select count(*) from outbox_event where event_type = ?", Integer.class, eventType);
    }
}
