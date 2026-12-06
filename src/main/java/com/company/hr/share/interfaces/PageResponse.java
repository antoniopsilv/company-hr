package com.company.hr.share.interfaces;

import java.util.List;
import java.util.function.Function;

import com.company.hr.share.domain.PageResult;

/** Resposta paginada da API. */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements) {

    public static <S, T> PageResponse<T> of(PageResult<S> result, Function<S, T> mapper) {
        return new PageResponse<>(result.content().stream().map(mapper).toList(),
                result.page(), result.size(), result.totalElements());
    }
}
