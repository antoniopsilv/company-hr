# company-hr

Serviço de gestão de colaboradores, departamentos e cargos do time de Gente & Gestão. Eventos de domínio são publicados de forma confiável via Transactional Outbox e Kafka.

## Arquitetura
company-hr/
├── .github/
│   ├── workflows/
│   │   ├── ci.yml
│   │   ├── kit-evals.yml
│   │   └── old_ci
│   └── pull_request_template.md
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── docs/
│   ├── adr/
│   │   ├── 0001-hexagonal-ddd.md
│   │   ├── 0002-kafka-transactional-outbox.md
│   │   ├── 0003-postgres-flyway-testcontainers.md
│   │   ├── 0004-api-versioning-and-delete.md
│   │   └── 0005-spring-boot-version.md
│   ├── ai-sessions/
│   │   ├── 2026-12-06-T00.md
│   │   ├── 2026-12-06-T01.md
│   │   ├── 2026-12-06-T03.md
│   │   ├── 2026-12-06-T04.md
│   │   ├── 2026-12-06-T05.md
│   │   ├── 2026-12-06-T06.md
│   │   ├── 2026-12-06-T07.md
│   │   ├── 2026-12-06-T08.md
│   │   ├── 2026-12-06-T09.md
│   │   ├── 2026-12-06-T10.md
│   │   ├── 2026-12-06-T11.md
│   │   └── README.md
│   ├── images/
│   │   └── company-hr-estrutura.png   (adicionar)
│   ├── architecture.puml
│   ├── prd.md
│   └── spec.md
├── infra/
│   └── ai/
│       ├── agents/
│       ├── evals/
│       ├── guardrails/
│       ├── prompts/
│       ├── skills/
│       ├── tasks/
│       ├── templates/
│       ├── check-ai-usage.ps1
│       ├── KIT.md
│       ├── README.md
│       ├── SECURITY.md
│       └── workflow.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
│       ├── java/
│       └── resources/
├── .dockerignore
├── .gitattributes
├── .githubworkflowsci.yml
├── .gitignore
├── AGENTS.md
├── AI_USAGE.md
├── docker-compose.yaml
├── Dockerfile
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
└── smoke-demo.ps1

Arquitetura hexagonal por módulo (`employee`, `department`, `position`), com DDD (agregados, value objects, serviços de domínio). Ver `docs/adr/0001-hexagonal-ddd.md`.

```
<módulo>/domain          entidades, value objects, eventos, portas de repositório
<módulo>/application     casos de uso (comando como record), exceções de aplicação
<módulo>/infrastructure  adapters JPA, Kafka, outbox, configuração (@Configuration)
<módulo>/interfaces      controllers REST, DTOs, ProblemDetail (T09)
share/                   AggregateRoot, DomainEvent, DomainException, portas compartilhadas
```

Regras impostas por `ArchitectureTest` (ArchUnit): `domain` não depende de Spring, JPA, Kafka ou Jackson; dependências entre camadas são respeitadas.

Diagrama: `docs/architecture.puml`.

## Stack

Java 21, Spring Boot 3.5.16, Spring Data JPA, PostgreSQL (banco padrão, ADR-0003), Flyway, Apache Kafka, springdoc 2.8.17, Actuator, JUnit 5, AssertJ, Testcontainers, ArchUnit, JaCoCo, Awaitility.

## Como rodar

Pré-requisito: JDK 21 e Docker (os testes de integração usam Testcontainers).

Build e testes (Windows PowerShell):

```powershell
.\mvnw.cmd clean verify
```

Relatório de cobertura: `target\site\jacoco\index.html`. O build falha se a cobertura de linhas for menor que 80%.

Execução local: a API REST existe (T09) e exige PostgreSQL e Kafka em `localhost` (o `docker-compose.yaml` da raiz sobe os dois; T10 traz a aplicação no compose): `docker compose up -d postgres kafka` e `.\mvnw.cmd spring-boot:run` (ou tudo em container: `docker compose up -d --build`; ver "Docker e observabilidade"). Swagger: `http://localhost:8080/swagger-ui.html`.

## Testes

- Domínio: unitários puros (`*Test`), sem Spring.
- Casos de uso: unitários com fakes em memória, sem Mockito.
- Arquitetura: `ArchitectureTest`.
- Contexto: `CompanyHrApplicationTests` (PostgreSQL via Testcontainers, sem mocks).
- Outbox: unitário do envelope (`EmployeeEventSerializerTest`) e integração com rollback (`EmployeeOutboxPublisherTest`, AC-05).
- Relay: unitário com fakes (`OutboxRelayTest`) e integração com Kafka real via Testcontainers, inclusive Kafka indisponível e depois disponível (`OutboxRelayKafkaTest`, AC-07).
- Consumidores: unitário do caso de uso e do log (`RecordEmployeeEventUseCaseTest`, `LoggingEventConsumerTest`), integração da idempotência (`JdbcEmployeeEventStoreTest`, AC-06) e E2E criar colaborador -> outbox -> Kafka -> `employee_events` (`EmployeeEventsEndToEndTest`).
- API: `@WebMvcTest` por controller (`*ControllerTest`) e HTTP ponta a ponta com PostgreSQL real (`ApiEndToEndTest`).
- Observabilidade: `ActuatorEndpointsTest` (health, probes, metrics, prometheus) e `StructuredLoggingTest` (log JSON com `eventId`).
- Adapters JPA: integração com Testcontainers (`*JpaAdapterTest`), cenários em Given/When/Then citando o AC. Classes `*Test` (o Surefire roda no `verify`; não há Failsafe).

## Qualidade e guardrails (T11)

Gate de cada task e do CI: `.\mvnw.cmd clean verify` (testes, `ArchitectureTest` e cobertura de linhas >= 80%).

| Guardrail | O que impede | Onde |
|---|---|---|
| ArchUnit: domínio sem frameworks, camadas, módulos desacoplados, `@Transactional` só em `application` | Acoplamento indevido e regra de negócio fora do lugar | `ArchitectureTest` |
| Migration imutável | PR que altera ou apaga migration existente (só `A`, criar nova versão) | `infra/ai/guardrails/check-migrations.ps1` (CI em PR) |
| Evals do kit | Skill, task ou doc quebrados (frontmatter, links, IDs REQ/AC, seções) e evidências fora do padrão | `infra/ai/evals/check-kit.ps1` (CI e agenda semanal) |
| Autoteste dos guardrails | Garante que os scripts acima de fato falham quando deveriam | `infra/ai/guardrails/tests.ps1` |
| Diário do kit | `AI_USAGE.md` sem as 10 seções | `infra/ai/check-ai-usage.ps1` (CI) |
| Segredos | Credenciais vazadas no histórico | gitleaks no `ci.yml` |
| Evidências | Task sem registro sanitizado | `docs/ai-sessions/` + checklist do PR (`.github/pull_request_template.md`) |

Exceção documentada da regra `@Transactional`: o pacote `..infrastructure.outbox..` (ciclo do relay e publicador `MANDATORY`) tem transações técnicas do outbox; casos de uso de negócio ficam em `application`.

Execução local (PowerShell 5.1 ou `pwsh`):

```powershell
powershell -File infra/ai/guardrails/tests.ps1                         # autoteste dos guardrails
powershell -File infra/ai/guardrails/check-migrations.ps1 -Base origin/main
powershell -File infra/ai/evals/check-kit.ps1
```

## Kit de IA

Engenharia com agentes (SDD + TDD + RDD) em `infra/ai/`. Índice: `infra/ai/README.md`. Diário de engenharia com agentes: `AI_USAGE.md`. Validação do kit: `powershell -File infra/ai/evals/check-kit.ps1`.

## API: departamentos (REQ-01, AC-01)

Criação de departamento (T09).

```
POST /api/v1/departments
{"name": "RH", "costCenterCode": "CC-100"}

201 Created
Location: /api/v1/departments/{id}
```

Regras:
- `name` obrigatório (ausente ou em branco: 400), sem espaços nas pontas, até 120 caracteres (excesso: 422).
- `costCenterCode` obrigatório (ausente ou em branco: 400), até 30 caracteres (excesso: 422).
- Nome já cadastrado: 409 (`DEPARTMENT_NAME_ALREADY_IN_USE`).
- Dados inválidos: 422 (`DomainException`).

## API: cargos (REQ-02)

Criação de cargo (T09).

```
POST /api/v1/positions
{"title": "Analista de RH", "level": "PLENO"}

201 Created
Location: /api/v1/positions/{id}
```

Regras:
- `title` obrigatório (ausente ou em branco: 400), sem espaços nas pontas, até 120 caracteres (excesso: 422).
- `level` obrigatório (ausente ou em branco: 400): `JUNIOR`, `PLENO` ou `SENIOR` (aceita minúsculas); valor desconhecido: 422.
- Dados inválidos: 422 (`DomainException`).

## API: colaboradores (REQ-03, REQ-07, REQ-08, REQ-10)

Criação de colaborador (T09).

```
POST /api/v1/employees
{"name": "Ana Souza", "email": "Ana.Souza@example.com", "departmentId": "uuid", "positionId": "uuid"}

201 Created
Location: /api/v1/employees/{id}
```

Regras:
- `name`, `email`, `departmentId` e `positionId` obrigatórios (ausentes ou em branco: 400, AC-08). `name` até 150 caracteres. `email` com formato válido, normalizado em minúsculas (AC-10).
- O colaborador nasce com `status=ACTIVE` e `createdAt` vindo do relógio injetado (REQ-07, AC-09).
- E-mail já cadastrado, inclusive com outra caixa: 409 (`EMPLOYEE_EMAIL_ALREADY_IN_USE`) (AC-02).
- `departmentId` ou `positionId` inexistente: 422 (`DEPARTMENT_NOT_FOUND`, `POSITION_NOT_FOUND`) (AC-02).
- E-mail malformado ou dados inválidos: 422 (`DomainException`) (AC-10).
- A criação gera `EmployeeCreatedEvent`, gravado no outbox na mesma transação (REQ-10, REQ-12).

## API: inativar, listar e buscar colaboradores (REQ-04, REQ-05, REQ-06, REQ-09, REQ-11)

Endpoints entregues na T09.

```
GET    /api/v1/employees?page=0&size=20          -> 200 {content, page, size, totalElements}
GET    /api/v1/employees/search?department=RH    -> 200 [colaboradores do departamento]
DELETE /api/v1/employees/{id}                    -> 204 (inativa; não remove)
```

Regras:
- Listagem paginada, base zero, ordenada por `createdAt` e `id`; `size` entre 1 e 100 (REQ-04).
- `search` filtra pelo nome do departamento; departamento sem colaboradores ou inexistente: 200 com lista vazia (REQ-05, AC-04).
- `search` sem `department` (ausente ou em branco): 400 (`DEPARTMENT_FILTER_REQUIRED`) (REQ-09, AC-11).
- `DELETE` inativa (soft delete, ADR-0004) e gera `EmployeeStatusChangedEvent` ACTIVE -> INACTIVE, gravado no outbox (REQ-06, REQ-11).
- Id inexistente: 404 (`EMPLOYEE_NOT_FOUND`). Colaborador já inativo: 204 sem novo evento (AC-03).

## Persistência (T03: PostgreSQL, Flyway, adapters JPA)

Adapters JPA implementam as portas de domínio em `<módulo>/infrastructure/persistence` (entidade `*JpaEntity`, mapper explícito e repositório Spring Data). O schema é versionado pelo Flyway em `src/main/resources/db/migration` e validado com `ddl-auto: validate`.

Comportamento coberto por testes de integração (Testcontainers, PostgreSQL 16):

| Porta | Método | Comportamento |
|---|---|---|
| `DepartmentRepository` | `save`, `findById`, `existsByName` | Salva e busca departamento; nome é único (REQ-01, AC-01) |
| `PositionRepository` | `save`, `findById` | Salva e busca cargo (REQ-02) |
| `EmployeeRepository` | `save`, `findById`, `existsByEmail` | Salva e busca colaborador; e-mail já normalizado em minúsculas (REQ-03, AC-02) |
| `EmployeeRepository` | `findAll(PageQuery)` | Lista paginada de colaboradores, ordenada por `createdAt` e `id` (REQ-04) |
| `EmployeeRepository` | `searchByDepartmentName(name)` | Colaboradores cujo departamento tem o nome informado (REQ-05). Departamento sem colaboradores, ou inexistente: lista vazia (AC-04) |

Paginação: `PageQuery(page, size)` é base zero; `PageResult` devolve `content`, `page`, `size` e `totalElements`. Os tipos ficam em `share/domain`, sem dependência de Spring.

## Eventos e Transactional Outbox (T04)

Os casos de uso nunca publicam no Kafka. Os eventos do agregado são serializados no envelope abaixo e gravados em `outbox_event` na MESMA transação do agregado (REQ-12). Se a gravação do outbox falhar, o colaborador também sofre rollback (AC-05). A publicação no Kafka é feita pelo relay (T07), fora do escopo desta task.

```json
{"eventId":"uuid","eventType":"EmployeeCreated","version":1,
 "occurredAt":"2026-01-10T12:00:00Z","aggregateId":"uuid",
 "data":{"name":"Ana Souza","email":"ana@example.com","departmentId":"uuid","positionId":"uuid"}}
```

- `EmployeeCreated.data`: `name`, `email`, `departmentId`, `positionId`.
- `EmployeeStatusChanged.data`: `previous`, `current`.
- Linha em `outbox_event`: `id = eventId`, `aggregate_type = Employee`, `aggregate_id`, `event_type`, `payload` (JSONB), `created_at`; `published_at` nulo até o relay publicar.
- O publicador exige transação ativa (`Propagation.MANDATORY`): sem transação, falha em vez de gravar fora dela.

### Relay: outbox para o Kafka (T07, REQ-13, AC-07)

O `OutboxRelay` lê os eventos pendentes (`published_at IS NULL`) em lotes, ordenados por `created_at, id`, com `FOR UPDATE SKIP LOCKED` (várias instâncias não publicam o mesmo evento). Para cada evento publica no tópico `hr.<agregado>.v1` (`hr.employee.v1`) com `key = aggregateId` e, só após a confirmação do Kafka, grava `published_at`.

- Falha do Kafka: o evento (e os seguintes do lote, para preservar a ordem por chave) permanece pendente e é tentado no próximo ciclo. Entrega at-least-once; consumidores devem ser idempotentes.
- Logs estruturados com `eventId` e `aggregateId`, sem PII.

| Propriedade | Padrão | Descrição |
|---|---|---|
| `hr.outbox.relay.enabled` | `true` | Liga o agendador (os testes o desligam e chamam o relay diretamente) |
| `hr.outbox.poll-interval` | `1000` | Intervalo entre ciclos, em ms (`fixedDelay`) |
| `hr.outbox.batch-size` | `50` | Máximo de eventos por ciclo |
| `hr.outbox.send-timeout` | `5s` | Tempo máximo de espera pela confirmação do Kafka |

### Consumidores internos (T08, REQ-14, REQ-15, AC-06)

Dois consumidores independentes (grupos próprios) leem `hr.employee.v1`:

- **Logging (REQ-14)**, grupo `hr-employee-logger`: um log estruturado por evento com `eventId`, `eventType`, `aggregateId`, `version` e `occurredAt`. O bloco `data` nunca é logado (sem PII, como e-mail e nome).
- **Histórico (REQ-15)**, grupo `hr-employee-history`: grava o evento em `employee_events` com `id = eventId`, via `INSERT ... ON CONFLICT (id) DO NOTHING`. Evento reentregue não duplica linha (AC-06). Entrega at-least-once do relay + escrita idempotente.

Mensagem malformada falha no consumidor e segue a política de erro padrão do Spring Kafka (novas tentativas e descarte com log), sem bloquear a partição.

| Propriedade | Padrão | Descrição |
|---|---|---|
| `hr.consumers.enabled` | `true` | Liga os consumidores (os testes os desligam; só o E2E os liga) |
| `spring.kafka.consumer.auto-offset-reset` | `earliest` | Grupo novo lê desde o início do tópico |

## Docker e observabilidade (T10, NFR-01)

O `docker-compose.yaml` sobe PostgreSQL 16, Kafka (modo KRaft) e a aplicação (`app`, Spring profile `docker`).

```powershell
docker compose up -d --build     # tudo: API em http://localhost:8080 (Swagger: /swagger-ui.html)
docker compose ps                # postgres, kafka e app devem ficar healthy
docker compose down              # para (acrescente -v para apagar o volume do PostgreSQL)
```

Rodar a aplicação fora do container (só a infraestrutura no Docker):

```powershell
docker compose up -d postgres kafka
.\mvnw.cmd spring-boot:run
```

Rede do Kafka: containers usam `kafka:29092`; o host usa `localhost:9092`. Se você já subiu o compose antes desta versão, rode `docker compose up -d` para recriar o Kafka com os dois listeners.

Imagem: `Dockerfile` multi-stage (build com JDK 21 e `mvnw`, execução em JRE 21 Alpine, usuário sem privilégios, sem testes no build: os testes rodam em `mvnw verify`).

### Actuator e logs

- `GET /actuator/health` (e `/health/liveness`, `/health/readiness`), `/actuator/metrics`, `/actuator/prometheus` (formato Prometheus).
- Logs em JSON (formato `logstash` do Spring Boot, `logging.structured.format.console`). Os logs de evento (relay e consumidores) trazem `eventId` e `aggregateId` como campos de topo, sem dados pessoais.

## Exemplos de chamadas

```powershell
curl.exe -s -X POST http://localhost:8080/api/v1/departments -H "Content-Type: application/json" -d '{\"name\":\"RH\",\"costCenterCode\":\"CC-100\"}' -i
curl.exe -s -X POST http://localhost:8080/api/v1/positions -H "Content-Type: application/json" -d '{\"title\":\"Analista\",\"level\":\"pleno\"}' -i
curl.exe -s -X POST http://localhost:8080/api/v1/employees -H "Content-Type: application/json" -d '{\"name\":\"Ana Souza\",\"email\":\"ana@example.com\",\"departmentId\":\"<id>\",\"positionId\":\"<id>\"}' -i
curl.exe -s "http://localhost:8080/api/v1/employees?page=0&size=20"
curl.exe -s "http://localhost:8080/api/v1/employees/search?department=RH"
curl.exe -s -X DELETE http://localhost:8080/api/v1/employees/<id> -i
```

O `id` de cada recurso vem no cabeçalho `Location` da resposta 201. Eventos: tópico `hr.employee.v1` (ver "Eventos e Transactional Outbox").
