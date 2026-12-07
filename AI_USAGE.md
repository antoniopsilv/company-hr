# Diário de engenharia com agentes

## 1. Setup

### Ferramentas e modelos

#### IDE STS (Spring Tools) / JetBrains
- **Uso:** Desenvolvimento e execução.
- **Por quê:** Já conhecidas; integração com Spring.

#### Claude (chat)
- **Uso:** Sugestão inicial de stack e arquitetura.
- **Por quê:** Aceleração do desenho inicial.

#### GitHub Copilot (agente)
- **Uso:** Criação do kit e implementação por tasks.
- **Por quê:** Opera no workspace com ferramentas de edição e terminal.

### Stack escolhida

- **Linguagem/plataforma:** Java 21 LTS (Records, Pattern Matching), Maven.
- **Framework e dados:** Spring Boot, Spring Data JPA, PostgreSQL, Flyway.
- **Mensageria:** Apache Kafka.
- **Qualidade:** JUnit 5, Testcontainers, ArchUnit.
- **Infra e docs:** Docker Compose, GitHub Actions, OpenAPI/Swagger, Actuator.
- **Mockito:** vem transitivo via `spring-boot-starter-test`; a preferência é por fakes in-memory (skill `test-strategy`).
- **Versão do Spring Boot:** 3.5.16 (ADR-0005, commit `03cbf59`); springdoc 2.8.17; Testcontainers gerenciado pelo Boot.

### Configuração do agente

- `AGENTS.md` curto na raiz (convenções e ponteiros) para economizar tokens.
- `infra/ai/`: agents (architect, implementer, reviewer), skills, tasks T00–T11, templates, SECURITY e workflow.
- Contexto mínimo por sessão: `AGENTS.md` + task + 1 skill + trecho da spec.
- Automações: ArchUnit, CI (GitHub Actions), checagem das seções deste diário (T11).

## 2. Divisão do trabalho

### Escolha da stack e escopo
- **Quem:** Agente livre (Claude) + eu.
- **Por quê:** Aceitei as indicações compatíveis com o escopo (PostgreSQL, Flyway etc.).

### Domínio inicial do Employee, VOs, eventos
- **Quem:** Agente livre + eu (revisão).
- **Por quê:** Antes de existirem skills; revisei contra DDD.

### `ArchitectureTest`
- **Quem:** Agente livre + eu (revisão).
- **Por quê:** Para certificar e proteger o padrão de arquitetura implementado no projeto.

### Ambiente Docker/CI/permissão do `mvnw`
- **Quem:** Eu.
- **Por quê:** Dependia do meu ambiente Windows e do repositório.

### PRD, spec, ADRs, kit `infra/ai`
- **Quem:** Agente + eu (decisões).
- **Por quê:** Skills nascem depois que o padrão do domínio estava estável.

### Tasks T00–T11
- **Quem:** Skills + agente implementer.
- **Por quê:** Padrão já codificado; as 8 skills foram criadas juntas no commit `03cbf59` (2026-12-06), depois do domínio inicial de Employee (`2d68c03`, 2026-12-05).

### Revisão e merge
- **Quem:** Eu.
- **Por quê:** Responsabilidade não delegada (seção 8).

## 3. Decisões

### D1 — Agregado registra eventos
- **O que o agente sugeriu:** `registerEvent` no `Employee`.
- **O que eu decidi:** Aceitei.
- **Por quê:** Coesão e encapsulamento; domínio independente de mecanismos externos.
- **Referência:** `Employee.java`

### D2 — Referência entre agregados
- **O que o agente sugeriu:** `departmentId`/`positionId` como UUID.
- **O que eu decidi:** Aceitei (a tipar com `DepartmentId`/`PositionId`).
- **Por quê:** Referência por identidade, baixo acoplamento.
- **Referência:** ADR-0001

### D3 — `reconstitute` separado de `create`
- **O que o agente sugeriu:** Factory única.
- **O que eu decidi:** Aceitei dois factories.
- **Por quê:** Reconstruir da persistência não é fato novo, não gera evento.
- **Referência:** `Employee.java`

### D4 — Código de erro
- **O que o agente sugeriu:** Exceção só com mensagem.
- **O que eu decidi:** Adicionei `code`; a revisão o moveu para a base (`DomainException.code()`).
- **Por quê:** Contrato de API estável e tratador genérico.
- **Referência:** `DomainException.java`

### D5 — Pacotes de `employee/application`
- **O que o agente sugeriu:** Classes planas.
- **O que eu decidi:** Subpacotes por papel: `command/`, `query/`, `port/`, `usecase/`, `exception/` (a skill `hexagonal-module` ainda cita `create/`, `inactivate/`: a alinhar).
- **Por quê:** Expansão e organização.
- **Referência:** `66f7e94`, `9c9d58e`

### D6 — Mensageria
- **O que o agente sugeriu:** —
- **O que eu decidi:** Kafka com Transactional Outbox, não MQ.
- **Por quê:** Evita dual-write; requisito prefere Kafka.
- **Referência:** ADR-0002

### D7 — Banco
- **O que o agente sugeriu:** —
- **O que eu decidi:** PostgreSQL padrão, sem H2.
- **Por quê:** Schema usa JSONB e índice parcial.
- **Referência:** ADR-0003

### D8 — Versão do Boot
- **O que o agente sugeriu:** Boot 4.2.0 no `pom.xml`.
- **O que eu decidi:** Boot 3.5.16 estável (opção A); springdoc 2.8.17; BOM fixo do Testcontainers removido.
- **Por quê:** springdoc 2.x e Testcontainers 1.x são alinhados ao Boot 3.x; menos artefatos a migrar.
- **Referência:** ADR-0005, `03cbf59`

### D9 — Formato único para a definição dos agentes
- **O que o agente sugeriu:** Mesmas seções em `architect`, `implementer` e `reviewer` (missão, entradas, permissões, dados proibidos, ciclo, parada, pronto, saída, relações, evolução).
- **O que eu decidi:** Aceitei 
- **Por quê:** O enunciado exige documentar permissões do agente e dados que não chegam ao modelo; formato igual facilita achar e comparar.
- **Referência:** `infra/ai/agents/*.md`

### D10 — Critério de parada e Definição de Pronto executável
- **O que o agente sugeriu:** Parar após 2 falhas iguais do mesmo teste; só concluir a task com `./mvnw verify`, ArchUnit, Flyway validate e gitleaks verdes.
- **O que eu decidi:** Aceitei 
- **Por quê:** Evita loops longos (casos do AC-05 e do relay) e tira da revisão humana as falhas mecânicas.
- **Referência:** `infra/ai/agents/implementer.md`

### D11 — Criar colaborador por nome, não só por id (REQ-16, pós-entrega)
- **O que o agente sugeriu:** Três opções para resolver `departmentId`/`positionId` por nome: (1)
  `departmentName` sozinho + `positionTitle`+`positionLevel` juntos; (2) só título, com erro de
  ambiguidade; (3) migration nova tornando `(title, level)` único.
- **O que eu decidi:** Opção 1.
- **Por quê:** `department.name` já é `UNIQUE` no schema, então nome sozinho é seguro; `position.title`
  não é único, então exigir também o nível evita ambiguidade sem precisar de migration nem de um novo
  código de erro para "resultado ambíguo". Mantém REQ-03 sem nenhuma regressão (ids continuam
  funcionando exatamente como antes).
- **Referência:** `infra/ai/tasks/T12-employee-create-by-name.md`, `docs/ai-sessions/2026-12-07-T12.md`, `docs/spec.md` (REQ-16, AC-12, AC-13).

## 4. Intervenções (mínimo 5)

### I1 — Permissão do `mvnw` no CI
- **O que o agente fez:** Gerou o projeto sem bit executável no `mvnw` para Linux.
- **Como foi detectado:** Falha do `./mvnw` no GitHub Actions (ubuntu).
- **Como corrigi:** `git update-index --chmod=+x mvnw`.
- **O que mudei para não repetir:** CI roda `./mvnw`; correção no commit `2bf3a72`. A execução do workflow no GitHub Actions é conferida no PR (pendência da T11).

### I2 — `ArchitectureTest` falhando com pacotes ainda vazios
- **O que o agente fez:** Regras sem tolerância a camadas inexistentes.
- **Como foi detectado:** Teste falhou por "should" sem classes.
- **Como corrigi:** `allowEmptyShould(true)` e `withOptionalLayers(true)`, para evoluir em entregas pequenas.
- **O que mudei:** Regra registrada na skill `hexagonal-module` (confirmado na skill); correção no commit `b499569`.

### I3 — Versão do ArchUnit incompatível com Java 21
- **O que o agente fez:** Sugeriu ArchUnit 1.3.0.
- **Como foi detectado:** Falha ao analisar classes do Java 21.
- **Como corrigi:** Atualizei para 1.4.1.
- **O que mudei:** Versão fixada em `${archunit.version}` no `pom.xml`.

### I4 — Exceção só com mensagem
- **O que o agente fez:** `DomainException` sem código.
- **Como foi detectado:** Revisão do contrato de erro da API.
- **Como corrigi:** `code()` na base de `DomainException` (e `ApplicationException`).
- **O que mudei:** Código estável em `DomainException.code()` e, na T05, `ConflictException` (409). A skill `domain-modeling` ainda não cita o código de erro (melhoria pendente).

### I5 — Docker/banco apontando errado
- **O que o agente fez:** Configuração do Postgres do compose e do CI com nomes divergentes.
- **Como foi detectado:** Ao subir o ambiente local (Windows) e ao ler o `ci.yml` (health check usava `-U postgres -d company_hr`, mas o serviço cria `hr`).
- **Como corrigi:** Alinhei compose e `ci.yml` ao banco/usuário `hr`.
- **O que mudei:** T11 valida o workflow; a decisão de usar Testcontainers torna o serviço Postgres do CI opcional.

### I6 — Versões incompatíveis no `pom.xml` (Boot 4.2.0 + springdoc 2.6.0 + Testcontainers 1.20.4)
- **O que o agente fez:** Combinou versões de gerações diferentes.
- **Como foi detectado:** Análise do `pom.xml` na revisão do kit.
- **Como corrigi:** Boot 3.5.16, springdoc 2.8.17 e Testcontainers pelo BOM do Boot (T00, ADR-0005, commit `03cbf59`).
- **O que mudei:** Decisão registrada em ADR; reavaliar Boot 4 (springdoc 3.x, Testcontainers 2.x) quando o ecossistema estabilizar.

## 5. Evolução das skills

### hexagonal-module
- **v1:** Criada em `03cbf59` com subpacotes por caso (`create/`, `inactivate/`).
- **Final:** Código real adotou `command/`, `query/`, `port/`, `usecase/`; regra ArchUnit estrita e exceção `@Transactional` em `..infrastructure.outbox..` (T11). T12 (pós-entrega, REQ-16) acrescentou a regra de resolver referência por atributo alternativo (nome) sempre dentro do use case, nunca no agregado.
- **Por quê:** Padrão real divergiu do texto (D5); falta atualizar o texto da skill.

### outbox-kafka-event
- **v1:** Criada em `03cbf59` (outbox + relay + consumidor).
- **Final:** Sem alteração de texto; aplicada em T04, T07 e T08 (`SKIP LOCKED`, idempotência por `ON CONFLICT`).
- **Por quê:** Skill funcionou como especificada.

### test-strategy
- **v1:** Criada em `03cbf59` (TDD, pirâmide, fakes).
- **Final:** Sem alteração de texto; aplicada em T01–T11 (RED antes de GREEN registrado nas sessões).
- **Por quê:** Skill funcionou como especificada.

### Demais skills
- **v1:** Criadas em `03cbf59`.
- **Final:** Sem alteração registrada nos commits.
- **Por quê:** Sem falha observada.

Registro cronológico complementar: `infra/ai/KIT.md` (tabela "Registro de evolução").

## 6. Prompts e skills

### Funcionaram

#### 1. Instrução da task (`infra/ai/prompts/start.md`)
- **Instrução:** "Implementar a task com ciclo RDD -> RED -> GREEN -> REFACTOR, commits manuais pelo autor, sem dados reais" (resumo no registro da T00).
- **Por quê funcionou:** Cada sessão em `docs/ai-sessions/` mostra o RED falhando pelo motivo certo antes do GREEN.

#### 2. Skill `test-strategy` (fakes em memória, Testcontainers só na infraestrutura)
- **Por quê funcionou:** Permitiu `CreateEmployeeUseCaseTest` sem Mockito (2 -> 7 casos na T05) e ITs reais de outbox, relay e consumidores.

### Falhou e foi reescrito

#### Teste do AC-05 (T04)
- **O que falhou:** `spy` sobre bean transacional causou `UnfinishedStubbing`.
- **Como foi reescrito:** Forçar falha real do banco (`aggregate_type` nulo) com spy só no serializador e `Mockito.reset`.

#### IT do relay (T07)
- **O que falhou:** Contexto em cache mantinha o agendador rodando (avisos do Hikari, 30 s de atraso).
- **Como foi reescrito:** `@DirtiesContext(AFTER_CLASS)`.

#### Regras ArchUnit (T11)
- **O que falhou:** As regras estritas falharam em 2 pontos reais (`@Transactional` técnico em `infrastructure.outbox`).
- **Como foi tratado:** Exceção documentada.

## 7. Verificação

- `ArchitectureTest` (ArchUnit) em todo build.
- Revisão humana do diff contra `docs/spec.md`; o agente `reviewer` só aponta violações.
- Histórico `test:` antes de `feat:` (TDD) conferido no PR.
- Testes de integração com Testcontainers (Postgres e Kafka), não só unitários.
- JaCoCo >= 80% e Flyway validate no CI (T11).
- Checagem de migrations imutáveis e gitleaks (T11).
- Revisão por amostragem: reescrever sem o agente trechos críticos (outbox, idempotência) para confirmar domínio.

## 8. O que eu não deleguei, e por quê

- **Decisões de arquitetura e ADRs finais:** responsabilidade de quem defende o desenho.
- **Revisão e merge de PRs.**
- **Configuração do ambiente local e CI:** dependem do meu ambiente.
- **Este diário:** o avaliador quer meu discernimento.
- **Definição de quais dados nunca chegam ao modelo.**

## 9. Números

- **Tempo total aproximado:** ~2 dias corridos (primeiro commit 2026-12-04 16:39, último 2026-12-06 23:22, 25 commits).
- **Tamanho do código gerado por agente:** 125 arquivos, ~5,4 mil linhas do `src`, geradas por agente por task T00–T11; commits e revisão foram humanos.

## 10. O que eu faria diferente

- Criar o kit (skills, spec e ADR de versões) antes do primeiro código de domínio, e avaliar qual modelo atende melhor cada tipo de tarefa antes de começar.
