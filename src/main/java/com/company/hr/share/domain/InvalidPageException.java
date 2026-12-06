package com.company.hr.share.domain;

/** Parâmetros de paginação inválidos: erro de requisição (400), não de regra de negócio (422). */
public class InvalidPageException extends DomainException {

    public InvalidPageException(String code, String message) {
        super(code, message);
    }
}
