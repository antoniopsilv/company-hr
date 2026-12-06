---
name: domain-modeling
description: Use ao criar/alterar regras de negócio em agregados, value objects e domain services.
---
## Regras
- Entidade rica: comportamento no agregado (`inactivate`), sem setters.
- Construção via factory (`create` gera evento; `reconstitute` não).
- VO imutável (`record`) que valida no construtor; falha -> `DomainException`.
- Invariante que cruza agregados (e-mail único, departamento existente) vive em domain service ou use case via porta.
- Eventos registrados no agregado (`registerEvent`), nunca publicados no domínio.
- Tempo injetado (`Instant now`), nunca `Instant.now()` no domínio.
- Operações idempotentes não emitem evento sem mudança.

## Definition of Done
Teste unitário puro (sem Spring) para cada invariante; padrão de `EmployeeTest`/`EmployeeFixtures`.

