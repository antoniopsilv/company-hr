package com.company.hr.share.application;

/** Recurso não encontrado (mapeado para 404 na camada de interfaces). */
public class NotFoundException extends ApplicationException {

    public NotFoundException(String code, String message) {
        super(code, message);
    }
}
