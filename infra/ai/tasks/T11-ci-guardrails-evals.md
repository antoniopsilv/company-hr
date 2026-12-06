# T11 — Guardrails avançados, evals e evidências
Spec: NFR-01   Skill: test-strategy   Depende de: T10
(JaCoCo e CI básico já entregues na T00.)
## RDD
- README §Qualidade, §Evals e §Kit de IA (link para `infra/ai/README.md` e `AI_USAGE.md`).
## Ciclo
| # | RED | GREEN |
|---|---|---|
| 1 | ArchUnit: regras novas (módulos sem acoplamento cruzado; `@Transactional` só em application) | ampliar `ArchitectureTest` |
| 2 | PR que edita migration existente falha | script no CI (`git diff --name-status` em `db/migration`, bloquear `M`/`D`) |
| 3 | Evals determinísticos falham se skill/task/doc quebrar (ver `infra/ai/evals/README.md`) | `infra/ai/evals/check-kit.ps1` no CI + workflow agendado |
| 4 | Vazamento de segredo | gitleaks no `ci.yml` |
| 5 | Diário sem seções | `infra/ai/check-ai-usage.ps1` no `ci.yml` |
| 6 | Evidências: cada task gera `docs/ai-sessions/AAAA-MM-DD-Txx.md` (sanitizado) | checklist do PR |
## DoD
CI verde; evals documentados e executando no CI e em agenda semanal.