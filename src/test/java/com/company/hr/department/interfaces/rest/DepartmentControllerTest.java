package com.company.hr.department.interfaces.rest;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.company.hr.department.application.command.CreateDepartmentCommand;
import com.company.hr.department.application.exception.DepartmentNameAlreadyInUseException;
import com.company.hr.department.application.usecase.CreateDepartmentUseCase;
import com.company.hr.department.domain.DepartmentId;
import com.company.hr.employee.infrastructure.config.EmployeeConfig;
import com.company.hr.share.domain.DomainException;

@WebMvcTest(controllers = DepartmentController.class, excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE, classes = EmployeeConfig.class))
class DepartmentControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CreateDepartmentUseCase createDepartment;

    @Test
    @DisplayName("REQ-01: Given corpo válido, When POST /api/v1/departments, Then 201 com Location")
    void createsDepartment() throws Exception {
        var id = DepartmentId.generate();
        when(createDepartment.execute(new CreateDepartmentCommand("RH", "CC-100"))).thenReturn(id);

        mvc.perform(post("/api/v1/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"RH\",\"costCenterCode\":\"CC-100\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/departments/" + id.value())));

        verify(createDepartment).execute(new CreateDepartmentCommand("RH", "CC-100"));
    }

    @Test
    @DisplayName("AC-08: Given nome em branco, When POST, Then 400 ProblemDetail com o campo inválido, sem chamar o caso de uso")
    void blankNameIsBadRequest() throws Exception {
        mvc.perform(post("/api/v1/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"costCenterCode\":\"CC-100\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("name"));

        verifyNoInteractions(createDepartment);
    }

    @Test
    @DisplayName("AC-08: Given JSON malformado, When POST, Then 400 ProblemDetail")
    void malformedJsonIsBadRequest() throws Exception {
        mvc.perform(post("/api/v1/departments").contentType(MediaType.APPLICATION_JSON).content("{nome"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("AC-01: Given nome já cadastrado, When POST, Then 409 com código DEPARTMENT_NAME_ALREADY_IN_USE")
    void duplicateNameIsConflict() throws Exception {
        when(createDepartment.execute(any())).thenThrow(new DepartmentNameAlreadyInUseException("RH"));

        mvc.perform(post("/api/v1/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"RH\",\"costCenterCode\":\"CC-100\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("DEPARTMENT_NAME_ALREADY_IN_USE"));
    }

    @Test
    @DisplayName("REQ-01: Given dado inválido segundo o domínio, When POST, Then 422 com o código do domínio")
    void domainViolationIsUnprocessable() throws Exception {
        when(createDepartment.execute(any()))
                .thenThrow(new DomainException("DEPARTMENT_NAME_INVALID", "Nome excede 120 caracteres"));

        mvc.perform(post("/api/v1/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"x\",\"costCenterCode\":\"CC-100\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("DEPARTMENT_NAME_INVALID"));
    }
}
