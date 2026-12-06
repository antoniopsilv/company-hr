# T02 — Position (domain + application)
Spec: REQ-02   Skill: domain-modeling, hexagonal-module   Depende de: T00
## RDD
- README §API: exemplo `POST /api/v1/positions` com `level`.
## Ciclo TDD
| # | AC | RED | GREEN |
|---|---|---|---|
| 1 | REQ-02 | `PositionTest`: title vazio / level inválido | `Position`, `PositionId`, `PositionLevel` (JUNIOR,PLENO,SENIOR) |
| 2 | REQ-02 | `CreatePositionUseCaseTest` | use case + porta + fake |
## DoD
verify verde.

