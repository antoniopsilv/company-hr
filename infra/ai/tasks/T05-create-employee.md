# T05 — Criar colaborador
Spec: REQ-03, REQ-07, REQ-08, REQ-10, AC-02, AC-09, AC-10   Skill: hexagonal-module, outbox-kafka-event   Depende de: T04
## RDD
- README §API: `POST /api/v1/employees` + resposta 201.
## Ciclo TDD
| # | AC | RED | GREEN |
|---|---|---|---|
| 1 | AC-02 | unit: e-mail duplicado -> conflito | `CreateEmployeeUseCase` |
| 2 | AC-02 | unit: department/position inexistente -> erro de negócio | checar via portas |
| 3 | REQ-10 | unit: sucesso salva + registra outbox | orquestração |
| 4 | REQ-10 | IT: employee + outbox persistidos | `@Transactional` |
## DoD
verify verde.

