# company-hr

Serviço de gestão de colaboradores, departamentos e cargos do time de Gente & Gestão. Eventos de domínio são publicados de forma confiável via Transactional Outbox e Kafka.

## Arquitetura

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

Execução local: ainda indisponível fora dos testes (sem endpoints REST até a T09). Persistência (T03), outbox (T04) e relay Kafka (T07) já existem; para rodar o relay é preciso PostgreSQL e Kafka (T10 traz o `docker compose`).

## Testes

- Domínio: unitários puros (`*Test`), sem Spring.
- Casos de uso: unitários com fakes em memória, sem Mockito.
- Arquitetura: `ArchitectureTest`.
- Contexto: `CompanyHrApplicationTests` (PostgreSQL via Testcontainers, sem mocks).
- Outbox: unitário do envelope (`EmployeeEventSerializerTest`) e integração com rollback (`EmployeeOutboxPublisherTest`, AC-05).
- Relay: unitário com fakes (`OutboxRelayTest`) e integração com Kafka real via Testcontainers, inclusive Kafka indisponível e depois disponível (`OutboxRelayKafkaTest`, AC-07).
- Consumidores: unitário do caso de uso e do log (`RecordEmployeeEventUseCaseTest`, `LoggingEventConsumerTest`), integração da idempotência (`JdbcEmployeeEventStoreTest`, AC-06) e E2E criar colaborador -> outbox -> Kafka -> `employee_events` (`EmployeeEventsEndToEndTest`).
- Adapters JPA: integração com Testcontainers (`*JpaAdapterTest`), cenários em Given/When/Then citando o AC. Classes `*Test` (o Surefire roda no `verify`; não há Failsafe).

## Kit de IA

Engenharia com agentes (SDD + TDD + RDD) em `infra/ai/`. Índice: `infra/ai/README.md`. Diário de engenharia com agentes: `AI_USAGE.md`. Validação do kit: `powershell -File infra/ai/evals/check-kit.ps1`.

## API: departamentos (REQ-01, AC-01)

Criação de departamento. O endpoint HTTP é entregue na T09; o contrato abaixo já é o alvo dos testes.

```
POST /api/v1/departments
{"name": "RH", "costCenterCode": "CC-100"}

201 Created
Location: /api/v1/departments/{id}
```

Regras:
- `name` obrigatório, sem espaços nas pontas, até 120 caracteres.
- `costCenterCode` obrigatório, até 30 caracteres.
- Nome já cadastrado: 409 (`DEPARTMENT_NAME_ALREADY_IN_USE`).
- Dados inválidos: 422 (`DomainException`).

## API: cargos (REQ-02)

Criação de cargo. O endpoint HTTP é entregue na T09; o contrato abaixo já é o alvo dos testes.

```
POST /api/v1/positions
{"title": "Analista de RH", "level": "PLENO"}

201 Created
Location: /api/v1/positions/{id}
```

Regras:
- `title` obrigatório, sem espaços nas pontas, até 120 caracteres.
- `level` obrigatório: `JUNIOR`, `PLENO` ou `SENIOR` (aceita minúsculas).
- Dados inválidos: 422 (`DomainException`).

## API: colaboradores (REQ-03, REQ-07, REQ-08, REQ-10)

Criação de colaborador. O endpoint HTTP é entregue na T09; o caso de uso (`CreateEmployeeUseCase`) e o contrato abaixo já são cobertos por testes.

```
POST /api/v1/employees
{"name": "Ana Souza", "email": "Ana.Souza@example.com", "departmentId": "uuid", "positionId": "uuid"}

201 Created
Location: /api/v1/employees/{id}
```

Regras:
- `name` obrigatório, até 150 caracteres. `email` obrigatório, formato válido, normalizado em minúsculas (AC-10).
- O colaborador nasce com `status=ACTIVE` e `createdAt` vindo do relógio injetado (REQ-07, AC-09).
- E-mail já cadastrado, inclusive com outra caixa: 409 (`EMPLOYEE_EMAIL_ALREADY_IN_USE`) (AC-02).
- `departmentId` ou `positionId` inexistente: 422 (`DEPARTMENT_NOT_FOUND`, `POSITION_NOT_FOUND`) (AC-02).
- E-mail malformado ou dados inválidos: 422 (`DomainException`) (AC-10).
- A criação gera `EmployeeCreatedEvent`, gravado no outbox na mesma transação (REQ-10, REQ-12).

## API: inativar, listar e buscar colaboradores (REQ-04, REQ-05, REQ-06, REQ-09, REQ-11)

Os endpoints HTTP são entregues na T09; os casos de uso (`InactivateEmployeeUseCase`, `ListEmployeesUseCase`, `SearchEmployeesUseCase`) e o contrato abaixo já são cobertos por testes.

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

## Endpoints e Docker

Serão documentados nas tasks correspondentes (T05, T06, T07, T08, T09 e T10): exemplos de chamadas, Swagger em `/swagger-ui.html`, tópico `hr.employee.v1`, `docker compose up`.