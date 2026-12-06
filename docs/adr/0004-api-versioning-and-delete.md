# ADR-0004: Versionamento por URI e DELETE como inativação
Status: aceito

## Decisão
- Prefixo `/api/v1` (simples, visível no Swagger).
- `DELETE /employees/{id}` inativa (soft delete) e emite `EmployeeStatusChangedEvent`. Não há remoção física, por auditoria bancária.

