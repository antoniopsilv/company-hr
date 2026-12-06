# T01 — Department (domain + application)
Spec: REQ-01, AC-01   Skill: domain-modeling, hexagonal-module   Depende de: T00
## RDD
- README §API: exemplo `POST /api/v1/departments`.
## Ciclo TDD
| # | AC | RED | GREEN |
|---|---|---|---|
| 1 | REQ-01 | `DepartmentTest`: nome/costCenter inválidos -> DomainException | `Department`, `DepartmentId` |
| 2 | AC-01 | `CreateDepartmentUseCaseTest`: nome duplicado -> conflito | use case + porta `DepartmentRepository` + fake |
## Arquivos
`department/domain/*`, `department/application/*`, testes e fakes.
## DoD
verify verde; ArchitectureTest verde.

