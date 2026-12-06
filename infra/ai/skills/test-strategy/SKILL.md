---
name: test-strategy
description: Use ao escrever qualquer teste; define TDD, tipos de teste e cobertura.
---
## TDD
RED (teste falha pelo motivo certo) -> GREEN (mínimo) -> REFACTOR. Commits `test:` antes de `feat:`.

## Pirâmide
| Alvo | Tipo | Ferramenta |
|---|---|---|
| domain | unitário puro | JUnit5 + AssertJ |
| use case | unitário com fakes in-memory (sem Mockito se possível) | JUnit5 |
| adapter JPA/Kafka/outbox | integração | Testcontainers (Postgres, Kafka) |
| controller | slice `@WebMvcTest` | MockMvc |
| arquitetura | `ArchitectureTest` | ArchUnit |

## Regras
- `@DisplayName("AC-xx: ...")` liga teste à spec.
- Um comportamento por teste; nome descreve resultado.
- Fixtures sintéticas em `*Fixtures`; sem PII.
- Sem `Thread.sleep`: usar Awaitility.
- Containers reutilizados via classe base/`@ServiceConnection`.
- Cobertura JaCoCo >= 80% (domain e application perto de 100%).

