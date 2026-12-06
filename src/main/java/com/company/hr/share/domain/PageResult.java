package com.company.hr.share.domain;

import java.util.List;

/** Resultado paginado. Tipo puro, sem dependência de Spring. */
public record PageResult<T>(List<T> content, int page, int size, long totalElements) {

    public PageResult {
        content = List.copyOf(content);
    }
}
