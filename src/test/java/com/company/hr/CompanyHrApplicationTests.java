package com.company.hr;

import com.company.hr.share.application.DomainEventPublisher;
import com.company.hr.support.PostgresTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/*
 * Valida que o contexto Spring sobe e que a fiação dos casos de uso está correta.
 * PostgreSQL real via Testcontainers. Adapters JPA de department, position e employee: prontos (T03).
 * TEMPORÁRIO: a porta abaixo tem adapter previsto em task futura e é mockada até lá:
 * - DomainEventPublisher: outbox/relay (T04, T07)
 * Remover o @MockitoBean ao implementar o respectivo adapter.
 */
@SpringBootTest
@Import(PostgresTestConfig.class)
class CompanyHrApplicationTests {

	@MockitoBean
	DomainEventPublisher domainEventPublisher;

	@Test
	void contextLoads() {
	}

}
