# T06 — Inativar, listar e buscar colaboradores
Spec: REQ-04, REQ-05, REQ-06, REQ-09, REQ-11, AC-03, AC-04, AC-11   Skill: hexagonal-module   Depende de: T05
## RDD
- README §API: GET, search, DELETE.
## Ciclo TDD
| # | AC | RED | GREEN |
|---|---|---|---|
| 1 | AC-03 | unit: id inexistente -> NotFound | `InactivateEmployeeUseCase` |
| 2 | REQ-11 | unit: ativo -> inativo grava outbox | idem |
| 3 | AC-03 | unit: já inativo -> sem evento | idempotência |
| 4 | REQ-04 | unit: `ListEmployeesQuery` paginada | query handler |
| 5 | AC-04 | unit: `SearchEmployeesQuery` vazio | query handler |
## DoD
verify verde.

