package com.company.hr.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * PostgreSQL 16 (mesma versão do docker-compose), iniciado uma vez por JVM de testes.
 * Uso: {@code @Import(PostgresTestConfig.class)} em testes de integração.
 */
@TestConfiguration(proxyBeanMethods = false)
public class PostgresTestConfig {

    private static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @Bean(destroyMethod = "") // o container é compartilhado entre contextos em cache
    @ServiceConnection
    PostgreSQLContainer<?> postgres() {
        return POSTGRES;
    }
}
