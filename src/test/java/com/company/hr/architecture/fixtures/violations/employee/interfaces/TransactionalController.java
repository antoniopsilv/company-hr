package com.company.hr.architecture.fixtures.violations.employee.interfaces;

import org.springframework.transaction.annotation.Transactional;

/** Fixture que viola de propósito: {@code @Transactional} fora de application. Não é um bean. */
@Transactional
public class TransactionalController {

    @Transactional
    public void handle() {
    }
}
