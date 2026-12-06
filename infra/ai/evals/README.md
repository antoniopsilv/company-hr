# Evals do kit

Objetivo: detectar quando skills, tasks e docs deixam de refletir o projeto. Determinísticos e baratos (sem chamar modelo).

| Eval | Verifica |
|---|---|
| frontmatter | toda `skills/*/SKILL.md` tem `name` (igual à pasta) e `description` |
| links | caminhos `infra/ai/...` e `docs/...` citados nos docs existem |
| ids | REQ/AC/NFR citados nas tasks existem em `docs/spec.md` |
| tasks | toda task tem seções RDD, Ciclo e DoD |
| diário | `AI_USAGE.md` mantém as 10 seções (`../check-ai-usage.ps1`, chamado no CI) |
| evidências | todo `docs/ai-sessions/*-Txx.md` tem `## Verificação` e nenhum dado fora do padrão sintético (e-mails só `@example.com`/`@company.com`, sem `senha=`/`token=`) |
| arquitetura/cobertura | `ArchitectureTest` e JaCoCo no `mvnw verify` |
| migrations | `../guardrails/check-migrations.ps1` bloqueia `M`/`D` em `db/migration` (CI em PR) |

Execução: `powershell -File infra/ai/evals/check-kit.ps1` ou `pwsh` (retorna código != 0 se falhar). Roda no CI a cada push/PR e semanalmente (`.github/workflows/kit-evals.yml`).

Autoteste: `powershell -File infra/ai/guardrails/tests.ps1` cria cópias temporárias quebradas (skill sem `name`, link inexistente, ID fora da spec, migration alterada, diário sem seção) e exige que cada guardrail FALHE; garante que os evals não "apodreçam" em silêncio.

## Evolução
- Nova skill/task: os checks a cobrem automaticamente.
- Incidente em que o agente errou: adicionar um check ou regra ArchUnit que o capture e registrar em `KIT.md`.
- Futuro: golden tasks executadas periodicamente por agente, comparando ArchUnit e testes.
