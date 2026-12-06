# Workflow SDD + TDD + RDD

```
PRD -> SPEC (REQ/AC) -> ADR -> TASKS -> [RDD -> RED -> GREEN -> REFACTOR] -> REVIEW -> MERGE
architect ----------------------------> implementer ---------------------> reviewer
```

## Como o time evolui o sistema
1. Mudou requisito? Editar `docs/prd.md` e `docs/spec.md` (novos REQ/AC) via PR.
2. Pedir ao architect: "gere a task Txx para REQ-nn" (usa `templates/task.md`).
3. Em sessão nova, pedir ao implementer: "execute infra/ai/tasks/Txx-*.md".
4. Pedir ao reviewer: "revise o diff da branch contra a task Txx".
5. Pessoa humana lê o diff e aprova. Agente nunca faz merge.

## Gate obrigatório ao fim de cada task (T0N)
- `.\mvnw.cmd clean verify` deve terminar com código 0: compila, roda todos os testes unitários e o `ArchitectureTest`, e aplica o gate de cobertura (JaCoCo >= 80% de linhas).
- `powershell -File infra/ai/evals/check-kit.ps1` deve imprimir `Kit OK`.
- Se o gate falhar, a task não está concluída: corrigir antes de pedir commit.
- Registrar o resultado (testes por classe e código de saída) em `docs/ai-sessions/AAAA-MM-DD-Txx.md`.

## Branches, PRs e evidências
- Uma branch e um PR por task: `feat/Txx-descricao`; PR cita REQ/AC e a task.
- Commits por ciclo: `test:` antes de `feat:`, depois `refactor:`.
- Ao fim da sessão, salvar versão sanitizada em `docs/ai-sessions/AAAA-MM-DD-Txx.md` (prompt, resumo, resultado do `verify`, link do PR).
- Falha de skill na v1: registrar em `KIT.md` (Registro de evolução); a pessoa humana registra no `AI_USAGE.md`.

## Economia de tokens
- Sessão por task; contexto = AGENTS.md + task + 1 skill + trecho da spec.
- Skills curtas, com referência sob demanda (`references/`).
- Não colar código existente no prompt: citar caminho.
- Templates em `templates/` evitam o agente "inventar" formato.

## Prompt padrão (cole e troque o ID)
```
Agent: infra/ai/agents/implementer.md. Task: infra/ai/tasks/T05-create-employee.md.
Siga RDD e TDD. Pare ao final com o relatório de ACs e o resultado do verify.
```