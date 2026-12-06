package com.company.hr;

import com.company.hr.department.domain.DepartmentRepository;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.share.application.DomainEventPublisher;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/*
 * Valida que o contexto Spring sobe e que a fiação dos casos de uso está correta.
 * TEMPORÁRIO: as portas abaixo têm adapters previstos em tasks futuras e são mockadas até lá:
 * - EmployeeRepository, DepartmentRepository, PositionRepository: adapters JPA (T03)
 * - DomainEventPublisher: outbox/relay (T04, T07)
 * Remover cada @MockitoBean ao implementar o respectivo adapter.
 */
@SpringBootTest
class CompanyHrApplicationTests {

	@MockitoBean
	EmployeeRepository employeeRepository;

	@MockitoBean
	DepartmentRepository departmentRepository;

	@MockitoBean
	PositionRepository positionRepository;

	@MockitoBean
	DomainEventPublisher domainEventPublisher;

	@Test
	void contextLoads() {
	}

}
