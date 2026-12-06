package com.company.hr.observability;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.company.hr.support.PostgresTestConfig;

/** NFR-01: Actuator com PostgreSQL real. Observability ligada (o Boot a desliga por padrão nos testes). */
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureObservability
@Import(PostgresTestConfig.class)
class ActuatorEndpointsTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("NFR-01: Given a aplicação no ar, When GET /actuator/health, Then 200 com status UP")
    void healthIsUp() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("NFR-01: Given probes habilitadas, When GET liveness e readiness, Then 200 UP (usado pelo healthcheck do Docker)")
    void probesAreUp() throws Exception {
        mvc.perform(get("/actuator/health/liveness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("NFR-01: Given métricas habilitadas, When GET /actuator/prometheus, Then 200 em formato Prometheus")
    void prometheusEndpointResponds() throws Exception {
        mvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("jvm_memory_used_bytes")));
    }

    @Test
    @DisplayName("NFR-01: Given métricas habilitadas, When GET /actuator/metrics, Then 200 com a lista de métricas")
    void metricsEndpointResponds() throws Exception {
        mvc.perform(get("/actuator/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isNotEmpty());
    }
}
