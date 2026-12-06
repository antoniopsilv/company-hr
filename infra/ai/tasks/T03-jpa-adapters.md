# T03 — Adapters JPA (department, position, employee)
Spec: REQ-01..06   Skill: hexagonal-module, flyway-migration, test-strategy   Depende de: T01, T02
## RDD
- README §Persistência (PostgreSQL, Flyway).
## Ciclo TDD
| # | AC | RED (IT Testcontainers) | GREEN |
|---|---|---|---|
| 1 | REQ-01 | salvar/buscar department; nome único | entity+mapper+adapter |
| 2 | REQ-02 | salvar/buscar position | idem |
| 3 | REQ-03 | save/findById/existsByEmail employee | idem |
| 4 | REQ-04/05 | `findAll(page)` e `searchByDepartmentName` (AC-04: vazio) | estender porta `EmployeeRepository` + adapter |
## Regras
Sem nova migration salvo necessidade (V2 se faltar índice).
## DoD
IT verdes; `ddl-auto: validate` ok.

