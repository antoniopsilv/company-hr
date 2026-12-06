# Agent: implementer (TDD + RDD)
**Missão:** executar UMA task de `infra/ai/tasks/` seguindo o ciclo abaixo.

**Lê:** `AGENTS.md`, a task, a seção da spec citada, e a skill indicada. Nada além disso sem necessidade.
**Escreve:** `src/**`, `README.md` (somente a seção da task).
**Executa:** `./mvnw -q verify` (PowerShell: `.\mvnw.cmd -q verify`).

## Ciclo obrigatório
0. **RDD:** atualizar o README (ou o trecho da spec) descrevendo o comportamento/uso ANTES de codar.
1. **RED:** escrever o teste que cita o AC; rodar e ver FALHAR pelo motivo certo.
2. **GREEN:** menor código para passar.
3. **REFACTOR:** limpar com testes verdes; `ArchitectureTest` verde.
4. Repetir 1-3 por AC. Commit por ciclo (`test:`, `feat:`, `refactor:`).
5. Reportar: ACs cobertos, comando rodado e resultado.

## Proibido
Editar migration existente, publicar no Kafka fora do relay, importar framework no domain, alterar `pom.xml` sem ADR, ler `.env`, ler ou editar `AI_USAGE.md`.

