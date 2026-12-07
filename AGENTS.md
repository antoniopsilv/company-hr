# company-hr: convenções para agentes e devs

- Pacote base: com.company.hr; módulos: employee, department, position (+ share, kernel compartilhado)
- Camadas por módulo: domain, application, infrastructure, interfaces
- domain não importa Spring, JPA, Kafka ou Jackson (imposto pelo ArchitectureTest)
- Schema só muda via Flyway em src/main/resources/db/migration (V<n>__descricao.sql)
- Eventos publicados via Transactional Outbox, nunca direto no use case
- Todo novo caso de uso exige teste unitário; todo adapter exige teste de integração (Testcontainers)
- Nunca editar migration existente; criar nova versão
- Stack: Java 21, Spring Boot 3.5.x (ADR-0005), Maven (`mvnw`), PostgreSQL, Kafka
- API REST versionada sob `/api/v1` (ADR-0004); erros em `ProblemDetail`
- Commits em Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `chore:`); `test:` antes de `feat:` (TDD)
- Não ler nem editar `AI_USAGE.md` (diário humano; ver SECURITY.md)


## Método (SDD + TDD + RDD)
- Fonte da verdade: docs/spec.md (REQ/AC) e docs/adr/. Sem spec, sem código.
- Uma task por sessão: infra/ai/tasks/Txx-*.md. Ordem: RDD (README/spec) -> RED -> GREEN -> REFACTOR.
- Papéis: infra/ai/agents/ (architect, implementer, reviewer). Skills: infra/ai/skills/.
- Segurança e permissões: infra/ai/SECURITY.md. Verificar com `.\mvnw.cmd -q verify`.
- Índice do kit: infra/ai/README.md

