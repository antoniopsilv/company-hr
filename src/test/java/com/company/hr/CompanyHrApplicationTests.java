package com.company.hr;

import com.company.hr.support.PostgresTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/*
 * Valida que o contexto Spring sobe e que a fiação dos casos de uso está correta.
 * PostgreSQL real via Testcontainers, sem mocks: adapters JPA (T03) e publicador de outbox (T04).
 */
@SpringBootTest
@Import(PostgresTestConfig.class)
class CompanyHrApplicationTests {

	@Test
	void contextLoads() {
	}

}
