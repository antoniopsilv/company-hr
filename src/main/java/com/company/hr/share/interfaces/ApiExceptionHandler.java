package com.company.hr.share.interfaces;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.company.hr.share.application.ApplicationException;
import com.company.hr.share.application.NotFoundException;
import com.company.hr.share.domain.ConflictException;
import com.company.hr.share.domain.DomainException;
import com.company.hr.share.domain.InvalidPageException;

/**
 * Traduz exceções em RFC 7807 {@code ProblemDetail} (docs/spec.md §Erros):
 * Conflict -> 409, DomainException -> 422, NotFound -> 404, requisição inválida -> 400.
 * Exceções do Spring MVC (corpo ilegível, parâmetro ausente, tipo inválido) já viram 400 pela classe base.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ConflictException.class)
    ProblemDetail conflict(ConflictException ex) {
        return problem(HttpStatus.CONFLICT, "Conflito", ex.code(), ex.getMessage());
    }

    @ExceptionHandler(InvalidPageException.class)
    ProblemDetail invalidPage(InvalidPageException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Requisição inválida", ex.code(), ex.getMessage());
    }

    @ExceptionHandler(DomainException.class)
    ProblemDetail domainRule(DomainException ex) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, "Regra de negócio violada", ex.code(), ex.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    ProblemDetail notFound(NotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Não encontrado", ex.code(), ex.getMessage());
    }

    @ExceptionHandler(ApplicationException.class)
    ProblemDetail invalidRequest(ApplicationException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Requisição inválida", ex.code(), ex.getMessage());
    }

    /** Corrida entre duas requisições: a unicidade foi garantida pelo banco. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail dataConflict(DataIntegrityViolationException ex) {
        log.warn("Violação de integridade no banco: {}", ex.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, "Conflito", "DATA_CONFLICT", "Registro conflita com dados existentes");
    }

    /** Rede de segurança: nunca devolve a mensagem interna ao cliente. */
    @ExceptionHandler(Exception.class)
    ProblemDetail unexpected(Exception ex) {
        log.error("Erro inesperado", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno", "INTERNAL_ERROR", "Erro interno");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of("field", error.getField(),
                        "message", String.valueOf(error.getDefaultMessage())))
                .toList();
        var body = ex.getBody();
        body.setTitle("Requisição inválida");
        body.setProperty("code", "VALIDATION_ERROR");
        body.setProperty("errors", errors);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String code, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setProperty("code", code);
        return problem;
    }
}
