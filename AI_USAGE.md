# Diário de engenharia com agentes

> Escrito por humano. Agentes não leem nem editam este arquivo (ver `infra/ai/SECURITY.md`).
> Evidências: `docs/ai-sessions/`, commits e PRs. Desenho do kit: `infra/ai/KIT.md`.
> Itens "(a preencher)" dependem da execução das tasks T00–T11.

## 1. Setup

### Ferramentas e modelos
| Ferramenta | Uso | Por quê |
| ---|---|---|
| IDE STS (Spring Tools) / JetBrains | Desenvolvimento e execução | Já conhecidas; integração com Spring |
| Claude (chat) | Sugestão inicial de stack e arquitetura | Aceleração do desenho inicial |
| GitHub Copilot (agente) | Criação do kit e implementação por tasks | Opera no workspace com ferramentas de edição e terminal |

### Stack escolhida
Java 21 LTS (Records, Pattern Matching), Spring Boot, Spring Data JPA, PostgreSQL, Flyway, Apache Kafka, Maven, JUnit 5, Testcontainers, ArchUnit, Docker Compose, GitHub Actions, OpenAPI/Swagger, Actuator.
Mockito vem transitivo via `spring-boot-starter-test`; a preferência é por fakes in-memory (skill `test-strategy`).
Versão do Spring Boot: pendente de decisão no ADR-0005.

### Configuração do agente
- `AGENTS.md` curto na raiz (convenções e ponteiros) para economizar tokens.
- `infra/ai/`: agents (architect, implementer, reviewer), skills, tasks T00–T11, templates, SECURITY e workflow.
- Contexto mínimo por sessão: `AGENTS.md` + task + 1 skill + trecho da spec.
- Automações: ArchUnit, CI (GitHub Actions), checagem das seções deste diário (T11).

## 2. Divisão do trabalho
| Parte | Skill / agente livre / eu / ambos | Por quê |
|---|---|---|
| Escolha da stack e escopo | Agente livre (Claude) + eu | Aceitei as indicações compatíveis com o escopo (PostgreSQL, Flyway etc.) |
| Domínio inicial do Employee, VOs, eventos | Agente livre + eu (revisão) | Antes de existirem skills; revisei contra DDD |
| `ArchitectureTest` | Ambos | Salvaguarda criada cedo para impedir erosão |
| Ambiente Docker/CI/permissão do `mvnw` | Eu | Dependia do meu ambiente Windows e do repositório |
| PRD, spec, ADRs, kit `infra/ai` | Agente + eu (decisões) | Skills nascem depois que o padrão do domínio estava estável |
| Tasks T00–T11 | Skills + agente implementer | Padrão já codificado (a preencher: quando cada skill foi criada) |
| Revisão e merge | Eu | Responsabilidade não delegada (seção 8) |

**Início (antes das skills):** o domínio de Employee e o `ArchitectureTest` foram feitos com prompts livres. As skills foram criadas depois, para codificar os padrões que se repetiam (camadas, outbox, migrations, testes).

## 3. Decisões
| # | Decisão | O que o agente sugeriu | O que eu decidi | Por quê | Referência |
|---|---|---|---|---|---|
| D1 | Agregado registra eventos | `registerEvent` no `Employee` | Aceitei | Coesão e encapsulamento; domínio independente de mecanismos externos | `Employee.java` |
| D2 | Referência entre agregados | `departmentId`/`positionId` como UUID | Aceitei (a tipar com `DepartmentId`/`PositionId`) | Referência por identidade, baixo acoplamento | ADR-0001 |
| D3 | `reconstitute` separado de `create` | Factory única | Aceitei dois factories | Reconstruir da persistência não é fato novo, não gera evento | `Employee.java` |
| D4 | Código de erro | Exceção só com mensagem | Adicionei `code`; a revisão o moveu para a base (`DomainException.code()`) | Contrato de API estável e tratador genérico | `DomainException.java` |
| D5 | Pacotes de `employee/application` | Classes planas | Subpacotes `create/`, `inactivate/`, `exception/` | Expansão e organização | (a preencher: commit) |
| D6 | Mensageria | — | Kafka com Transactional Outbox, não MQ | Evita dual-write; requisito prefere Kafka | ADR-0002 |
| D7 | Banco | — | PostgreSQL padrão, sem H2 | Schema usa JSONB e índice parcial | ADR-0003 |
| D8 | Versão do Boot | Boot 4.2.0 no `pom.xml` | (pendente) | springdoc 2.x e Testcontainers 1.x são alinhados ao Boot 3.x | ADR-0005 |

## 4. Intervenções (mínimo 5)

### I1 — Permissão do `mvnw` no CI
- O que o agente fez: gerou o projeto sem bit executável no `mvnw` para Linux.
- Como foi detectado: falha do `./mvnw` no GitHub Actions (ubuntu).
- Como corrigi: `git update-index --chmod=+x mvnw`.
- O que mudei para não repetir: CI roda `./mvnw` (a preencher: verificação na T11).

### I2 — `ArchitectureTest` falhando com pacotes ainda vazios
- O que o agente fez: regras sem tolerância a camadas inexistentes.
- Como foi detectado: teste falhou por "should" sem classes.
- Como corrigi: `allowEmptyShould(true)` e `withOptionalLayers(true)`, para evoluir em entregas pequenas.
- O que mudei: regra registrada na skill `hexagonal-module` (a preencher: confirmar).

### I3 — Versão do ArchUnit incompatível com Java 21
- O que o agente fez: sugeriu ArchUnit 1.3.0.
- Como foi detectado: falha ao analisar classes do Java 21.
- Como corrigi: atualizei para 1.4.1.
- O que mudei: versão fixada em `${archunit.version}` no `pom.xml`.

### I4 — Exceção só com mensagem
- O que o agente fez: `DomainException` sem código.
- Como foi detectado: revisão do contrato de erro da API.
- Como corrigi: `code()` na base de `DomainException` (e `ApplicationException`).
- O que mudei: skill `domain-modeling` exige código de erro estável (a preencher).

### I5 — Docker/banco apontando errado
- O que o agente fez: configuração do Postgres do compose e do CI com nomes divergentes.
- Como foi detectado: ao subir o ambiente local (Windows) e ao ler o `ci.yml` (health check usava `-U postgres -d company_hr`, mas o serviço cria `hr`).
- Como corrigi: alinhei compose e `ci.yml` ao banco/usuário `hr`.
- O que mudei: T11 valida o workflow; a decisão de usar Testcontainers torna o serviço Postgres do CI opcional.

### I6 — Versões incompatíveis no `pom.xml` (Boot 4.2.0 + springdoc 2.6.0 + Testcontainers 1.20.4)
- O que o agente fez: combinou versões de gerações diferentes.
- Como foi detectado: análise do `pom.xml` na revisão do kit.
- Como corrigi: (a preencher na T00, ADR-0005).
- O que mudei: (a preencher).

## 5. Evolução das skills
| Skill | v1 | Final | Por quê |
|---|---|---|---|
| hexagonal-module | (a preencher) | (a preencher) | Incluir subpacotes por caso de uso (D5) |
| outbox-kafka-event | (a preencher) | (a preencher) | |
| test-strategy | (a preencher) | (a preencher) | |
| demais | (a preencher) | (a preencher) | |

Registro cronológico complementar: `infra/ai/KIT.md` (tabela "Registro de evolução").

## 6. Prompts e skills

### Funcionaram
1. (a preencher: instrução de skill na íntegra e por quê)
2. (a preencher: prompt na íntegra e por quê)

### Falhou e foi reescrito
- (a preencher: versão que falhou, sintoma, reescrita)

## 7. Verificação
- `ArchitectureTest` (ArchUnit) em todo build.
- Revisão humana do diff contra `docs/spec.md`; o agente `reviewer` só aponta violações.
- Histórico `test:` antes de `feat:` (TDD) conferido no PR.
- Testes de integração com Testcontainers (Postgres e Kafka), não só unitários.
- JaCoCo >= 80% e Flyway validate no CI (T11).
- Checagem de migrations imutáveis e gitleaks (T11).
- Revisão por amostragem: reescrever sem o agente trechos críticos (outbox, idempotência) para confirmar domínio.

## 8. O que eu não deleguei, e por quê
- Decisões de arquitetura e ADRs finais: responsabilidade de quem defende o desenho.
- Revisão e merge de PRs.
- Configuração do ambiente local e CI (dependem do meu ambiente).
- Este diário: o avaliador quer meu discernimento.
- Definição de quais dados nunca chegam ao modelo.

## 9. Números
- Tempo total aproximado: (a preencher)
- % estimada de código escrito por agentes: (a preencher)
- Custo estimado (tokens ou US$): (a preencher)

## 10. O que eu faria diferente
(a preencher ao final; candidato: criar o kit e a spec antes do primeiro código de domínio, em vez de depois.)

