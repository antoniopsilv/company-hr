# T09 — Interfaces REST
Spec: REQ-01..06, AC-01..03, AC-08   Skill: hexagonal-module   Depende de: T06
## RDD
- README §API completo + link Swagger (`/swagger-ui.html`).
## Ciclo TDD
| # | AC | RED (`@WebMvcTest`) | GREEN |
|---|---|---|---|
| 1 | REQ-01/02/03 | 201 + Location para POSTs | controllers + DTO record |
| 2 | AC-08 | corpo inválido -> 400 ProblemDetail | Bean Validation |
| 3 | AC-01/02/03 | 409/422/404 mapeados | `@RestControllerAdvice` |
| 4 | REQ-04..06 | GET paginado, search, DELETE 204 | controllers |
## DoD
verify verde; OpenAPI exibe `/api/v1`.

