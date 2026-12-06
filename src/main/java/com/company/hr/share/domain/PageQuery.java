package com.company.hr.share.domain;

/** Pedido de página (base zero). Tipo puro, sem dependência de Spring. */
public record PageQuery(int page, int size) {

    public static final int MAX_SIZE = 100;

    public PageQuery {
        if (page < 0) {
            throw new InvalidPageException("PAGE_INVALID", "Página deve ser maior ou igual a zero");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new InvalidPageException("PAGE_SIZE_INVALID", "Tamanho deve estar entre 1 e " + MAX_SIZE);
        }
    }
}