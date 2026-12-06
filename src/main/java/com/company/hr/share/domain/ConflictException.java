package com.company.hr.share.domain;

/** Violação de unicidade/estado conflitante (mapeada para 409 na camada de interfaces). Java puro. */
public class ConflictException extends RuntimeException {

    private final String code;

    public ConflictException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
