# Evals do kit

Objetivo: detectar quando skills, tasks e docs deixam de refletir o projeto. Determinísticos e baratos (sem chamar modelo).

| Eval | Verifica |
|---|---|
| frontmatter | toda `skills/*/SKILL.md` tem `name` (igual à pasta) e `description` |
| links | caminhos `infra/ai/...` e `docs/...` citados nos docs existem |
| ids | REQ/AC/NFR citados nas tasks existem em `docs/spec.md` |
| tasks | toda task tem seções RDD, Ciclo e DoD |
| diário | `AI_USAGE.md` mantém as 10 seções (`../check-ai-usage.ps1`) |
| arquitetura/cobertura | `ArchitectureTest` e JaCoCo no `mvnw verify` |

Execução: `pwsh infra/ai/evals/check-kit.ps1` (retorna código != 0 se falhar).

## Evolução
- Nova skill/task: os checks a cobrem automaticamente.
- Incidente em que o agente errou: adicionar um check ou regra ArchUnit que o capture e registrar em `KIT.md`.
- Futuro: golden tasks executadas periodicamente por agente, comparando ArchUnit e testes.
