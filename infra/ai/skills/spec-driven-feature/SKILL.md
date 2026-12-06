---
name: spec-driven-feature
description: Use ao iniciar qualquer feature ou mudança de requisito; garante spec antes de código.
---
## Quando usar
Nova feature, mudança de regra, nova integração. NÃO usar para correção de typo.

## Regras
- Sem REQ/AC em `docs/spec.md`, não há código.
- Mudança de decisão arquitetural -> novo ADR em `docs/adr/`.
- Gerar task a partir de `templates/task.md`; uma task por sessão.
- Task começa por RDD (README/spec) e segue TDD.

## Definition of Done
Spec com IDs, task criada, ADR (se aplicável). Sem código.

## Ver também
hexagonal-module, test-strategy.

