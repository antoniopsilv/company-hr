# Prompt de início (implementação passo a passo, commits manuais)

Cole em uma sessão nova. Para outra task, troque o ID (ex.: `T05-create-employee.md`).

```text
Agent: infra/ai/agents/implementer.md. Leia AGENTS.md, infra/ai/README.md, infra/ai/SECURITY.md e infra/ai/workflow.md.

CONTEXTO
Projeto company-hr (Java 21, Spring Boot, DDD + Hexagonal). Já existe código do módulo employee (domain e parte de application), ArchitectureTest, migration V1 e CI. Vamos REFATORAR e completar aproveitando o que existe, executando UMA task por vez de infra/ai/tasks/ (ordem T00 -> T11). Eu preciso defender cada decisão em entrevista técnica.

REGRAS DE GIT (obrigatórias)
1. O agente NÃO executa git add, git commit, git push, git merge, git checkout -b nem qualquer comando que altere o repositório. Somente leitura: git status, git diff, git log.
2. Quem commita é o usuário (antoniopsilv), manualmente, a cada etapa.
3. A cada ponto de commit, o agente PARA e entrega:
   - Os arquivos alterados (git status --short)
   - Mensagem de commit sugerida (inglês, imperativo, curta): "test: ... (AC-xx)", "feat: ...", "refactor: ...", "docs: ..."
   - Os comandos prontos para eu copiar, por exemplo:
       git add <arquivos específicos>
       git commit -m "<mensagem>"
   - Nunca sugerir "git add ." nem incluir AI_USAGE.md, .env ou target/.
   - Nunca sugerir trailer Co-authored-by nem citar Copilot/IA na mensagem.
4. Só continua após eu responder "commitado" ou "próximo".
5. Branch por task (feat/Txx-descricao): o agente apenas me diz o comando git checkout -b para eu rodar.

PASSO 0 (antes de T00) — organizar o que já existe
- Rode git --no-pager status (somente leitura).
- Proponha 3 commits separados para docs/ e infra/ (kit) e para o ci.yml, com os comandos git add/commit específicos de cada um. Leia o diff do ci.yml antes de descrever.
- NÃO leia nem edite AI_USAGE.md; eu o commito à parte.
- Pare e aguarde meu "commitado".

PASSO A PASSO POR TASK
Para cada task Txx, em sessão focada:
1. ANTES de codar, me explique em até 10 linhas: objetivo, por que existe, qual REQ/AC cobre, qual padrão (DDD/hexagonal/outbox) e quais alternativas foram descartadas. Aguarde meu "ok".
2. RDD: atualize README/spec e pare para o commit (docs:).
3. Para cada linha da tabela do ciclo: RED (rode e mostre FALHAR pelo motivo certo) -> pare para commit test: -> GREEN (mínimo) -> rode e mostre verde -> pare para commit feat: -> REFACTOR com testes verdes -> pare para commit refactor:.
4. Reaproveite o código existente: leia primeiro as classes em src/main/java/com/company/hr/employee e share, e refatore em vez de recriar. Liste o que manteve, o que mudou e por quê.
5. Rode: .\mvnw.cmd -q verify (e o teste específico da task com -Dtest=...). Rode também powershell -File infra/ai/evals/check-kit.ps1. Mostre o resultado real; se falhar, diga o motivo, não esconda.
6. Ao final da task entregue um RELATÓRIO DE DEFESA:
   - ACs cobertos e qual teste prova cada um
   - Decisões de design e alternativas descartadas
   - "Como eu explicaria isso na entrevista" (5 linhas)
   - 3 perguntas difíceis que um entrevistador faria sobre esta etapa, com resposta curta
   - Como rodar/verificar manualmente (comando + saída esperada)
   - Salve a versão sanitizada em docs/ai-sessions/AAAA-MM-DD-Txx.md
7. PARE e aguarde meu "próxima" antes da task seguinte. Eu faço a revisão, o commit, o push e o PR.

LIMITES (SECURITY.md)
Não altere pom.xml sem ADR/task que peça; ADR-0005 é decisão MINHA: se a T00 depender dela e estiver PENDENTE, pare e me apresente as opções com prós/contras. Não edite migration já commitada (crie V2). Sem dados reais/PII. Não leia .env.

COMECE pelo PASSO 0 e depois pela T00.
```

## Antes de colar
- Decidir a ADR-0005 (Boot 3.5.x ou 4.x).
- Antes de cada commit: `git diff --staged`.
- Conferir autoria depois: `git --no-pager log -1 --format='%h %an <%ae> %s'`.
