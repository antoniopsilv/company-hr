## Resumo

<!-- O que muda e por quê. Cite REQ/AC/NFR da spec. -->

## Checklist (evidências e guardrails)

- [ ] `docs/ai-sessions/AAAA-MM-DD-Txx.md` criado para a task: prompt/resumo, ciclo RED -> GREEN, **Verificação** (resultado do `verify`), sanitizado (sem dados pessoais, credenciais ou payloads reais)
- [ ] Testes escritos antes do código (RED -> GREEN) e `.\mvnw.cmd clean verify` verde
- [ ] README atualizado (RDD) quando o contrato, a API ou a configuração mudam
- [ ] Migration: nova versão `V<n>__descricao.sql`; nenhuma existente foi editada ou apagada
- [ ] Sem alteração de `pom.xml`, CI, Dockerfile ou `docs/adr/` sem task/ADR explícita (se houve, citar a task)
- [ ] `powershell -File infra/ai/guardrails/tests.ps1` e `infra/ai/evals/check-kit.ps1` verdes
- [ ] Revisado com a skill `pr-review-checklist`

## Como testar

<!-- Comandos e resultado esperado. -->
