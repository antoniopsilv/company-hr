# T00 — Fundação, guardrails mínimos e correções
Spec: NFR-01, ADR-0005   Skill: flyway-migration, test-strategy   Depende de: — (ADR-0005 decidido por humano)
## RDD
- README §Arquitetura (hexagonal/DDD + diagrama), §Como rodar (build, testes, banco padrão = PostgreSQL), §Kit de IA (links para `infra/ai/README.md` e `AI_USAGE.md`).
- `docs/architecture.puml` (PlantUML: módulos, camadas, outbox -> Kafka -> consumidores).
## Ciclo TDD
| # | Objetivo | RED | GREEN |
|---|---|---|---|
| 1 | Contexto Spring sobe | `CompanyHrApplicationTests` com Testcontainers Postgres+Kafka falha | alinhar `pom.xml` (Boot/springdoc/Testcontainers conforme ADR-0005) e `application.yml` (`ddl-auto: validate` dentro de `hibernate`) |
| 2 | Flyway aplica V1 e valida schema | IT valida tabelas | ajustar |
| 3 | Cobertura < 80% quebra o build | JaCoCo `check` | `pom.xml` (+JaCoCo, Awaitility) |
| 4 | CI mínimo desde o início | PR sem `verify` verde não passa | `.github/workflows/ci.yml` (`./mvnw -q verify`; bit executável do `mvnw` versionado) |
## Arquivos
`pom.xml`, `application.yml`, `AGENTS.md`, `README.md`, `docs/architecture.puml`, `.github/workflows/ci.yml`.
## DoD
`mvnw verify` verde; ADR-0005 = ACEITO (decisão humana); CI verde.