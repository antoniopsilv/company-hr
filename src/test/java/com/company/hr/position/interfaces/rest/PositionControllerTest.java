package com.company.hr.position.interfaces.rest;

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

import com.company.hr.employee.infrastructure.config.EmployeeConfig;
import com.company.hr.position.application.command.CreatePositionCommand;
import com.company.hr.position.application.usecase.CreatePositionUseCase;
import com.company.hr.position.domain.PositionId;
import com.company.hr.share.domain.DomainException;

@WebMvcTest(controllers = PositionController.class, excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE, classes = EmployeeConfig.class))
class PositionControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CreatePositionUseCase createPosition;

    @Test
    @DisplayName("REQ-02: Given corpo válido, When POST /api/v1/positions, Then 201 com Location")
    void createsPosition() throws Exception {
        var id = PositionId.generate();
        when(createPosition.execute(new CreatePositionCommand("Analista de RH", "PLENO"))).thenReturn(id);

        mvc.perform(post("/api/v1/positions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Analista de RH\",\"level\":\"PLENO\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/positions/" + id.value())));

        verify(createPosition).execute(new CreatePositionCommand("Analista de RH", "PLENO"));
    }

    @Test
    @DisplayName("AC-08: Given título ausente, When POST, Then 400 ProblemDetail, sem chamar o caso de uso")
    void missingTitleIsBadRequest() throws Exception {
        mvc.perform(post("/api/v1/positions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\":\"PLENO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("title"));

        verifyNoInteractions(createPosition);
    }

    @Test
    @DisplayName("REQ-02: Given nível desconhecido, When POST, Then 422 com POSITION_LEVEL_INVALID")
    void unknownLevelIsUnprocessable() throws Exception {
        when(createPosition.execute(any()))
                .thenThrow(new DomainException("POSITION_LEVEL_INVALID", "Nível inválido: X"));

        mvc.perform(post("/api/v1/positions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Analista\",\"level\":\"X\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("POSITION_LEVEL_INVALID"));
    }
}
