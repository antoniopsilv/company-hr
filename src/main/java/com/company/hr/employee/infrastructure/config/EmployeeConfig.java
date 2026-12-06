package com.company.hr.employee.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.company.hr.employee.domain.EmployeeEmailUniquenessService;
import com.company.hr.employee.domain.EmployeeRepository;

/**
 * Registra serviços de domínio como beans. O domínio não usa anotações Spring (ver ArchitectureTest).
 */
@Configuration
public class EmployeeConfig {

    @Bean
    EmployeeEmailUniquenessService employeeEmailUniquenessService(EmployeeRepository repository) {
        return new EmployeeEmailUniquenessService(repository);
    }
}
