# Kit de engenharia com agentes (SDD + TDD + RDD)

| Camada | Local | Função |
|---|---|---|
| Requisitos | `docs/prd.md`, `docs/spec.md`, `docs/adr/` | O quê e por quê |
| Agentes | `infra/ai/agents/` | architect, implementer, reviewer |
| Skills | `infra/ai/skills/` | Como, por tema |
| Tasks | `infra/ai/tasks/T00..T11` | Plano executável (RDD -> RED -> GREEN -> REFACTOR) |
| Templates | `infra/ai/templates/` | Formato fixo (economia de tokens) |
| Segurança | `infra/ai/SECURITY.md` | Dados proibidos e permissões |
| Desenho do kit | `infra/ai/KIT.md`, `workflow.md` | Justificativas e uso |
| Prompt de início | `infra/ai/prompts/start.md` | Prompt passo a passo (commits manuais pelo humano) |
| Evals | `infra/ai/evals/` (T11) | Verifica se as skills ainda funcionam |
| Diário (humano) | `AI_USAGE.md` (raiz), `docs/ai-sessions/` | O que de fato aconteceu; agente não lê nem edita |

Ordem de execução: T00 -> T01/T02 -> T03 -> T04 -> T05 -> T06 -> T07 -> T08 -> T09 -> T10 -> T11.
T00 já entrega CI mínimo, JaCoCo e diagrama; T11 acrescenta guardrails avançados e evals.
T12 é uma evolução pós-entrega (aditiva, REQ-16): não faz parte do caminho crítico T00-T11.
Início rápido: ver `workflow.md` (prompt padrão). Validar o kit: `pwsh infra/ai/evals/check-kit.ps1`.


## Guardrails e evals

- Evals determinísticos do kit: `infra/ai/evals/README.md` (script `infra/ai/evals/check-kit.ps1`).
- Guardrails de CI: `infra/ai/guardrails/check-migrations.ps1` (migration imutável) e `infra/ai/guardrails/tests.ps1` (autoteste: cada guardrail precisa falhar quando deve).
- Diário: `infra/ai/check-ai-usage.ps1`. Visão geral na seção Qualidade e guardrails do README da raiz.

