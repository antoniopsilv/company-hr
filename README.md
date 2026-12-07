# company-hr

Serviço de gestão de colaboradores, departamentos e cargos do time de Gente & Gestão. Eventos de domínio são publicados de forma confiável via **Transactional Outbox** + **Kafka**.

## Sumário

- [Arquitetura](#arquitetura)
- [Stack e banco de dados](#stack-e-banco-de-dados)
- [Como rodar](#como-rodar)
- [Build e testes](#build-e-testes)
- [Docker e Docker Compose](#docker-e-docker-compose)
- [API: Swagger e endpoints](#api-swagger-e-endpoints)
- [Exemplos de chamadas](#exemplos-de-chamadas)
- [Eventos assíncronos (Outbox + Kafka)](#eventos-assíncronos-outbox--kafka)
- [Observabilidade](#observabilidade)
- [Qualidade e guardrails](#qualidade-e-guardrails)
- [Kit de IA e skills](#kit-de-ia-e-skills)

## Arquitetura

Arquitetura **hexagonal por módulo** (`employee`, `department`, `position`), com **DDD** (agregados, value objects, serviços de domínio). Detalhes em [`docs/adr/0001-hexagonal-ddd.md`](docs/adr/0001-hexagonal-ddd.md).

```
<módulo>/domain          entidades, value objects, eventos, portas de repositório
<módulo>/application     casos de uso (comando como record), exceções de aplicação
<módulo>/infrastructure  adapters JPA, Kafka, outbox, configuração (@Configuration)
<módulo>/interfaces      controllers REST, DTOs, ProblemDetail
share/                   AggregateRoot, DomainEvent, DomainException, portas compartilhadas
```

Regras impostas por `ArchitectureTest` (ArchUnit): `domain` não depende de Spring, JPA, Kafka ou Jackson; dependências entre camadas são respeitadas.

Diagrama: [`docs/architecture.puml`](docs/architecture.puml) · [`docs/estrutura-projeto.png`](docs/estrutura-projeto.png).

## Stack e banco de dados

Java 21 · Spring Boot 3.5.16 · Spring Data JPA · Flyway · Apache Kafka · springdoc 2.8.17 · Actuator · JUnit 5 · AssertJ · Testcontainers · ArchUnit · JaCoCo · Awaitility.

> **Banco de dados padrão: PostgreSQL 16** (ADR-0003). Não há H2 configurado — tanto em desenvolvimento quanto em testes de integração o PostgreSQL é usado (localmente via `docker-compose.yaml`, nos testes via Testcontainers).

## Como rodar

Pré-requisitos: **JDK 21** e **Docker** (os testes de integração usam Testcontainers).

### Opção A — só a infraestrutura em Docker, app local

```powershell
docker compose up -d postgres kafka
.\mvnw.cmd spring-boot:run
```

### Opção B — tudo em container

Veja [Docker e Docker Compose](#docker-e-docker-compose).

Depois de subir, a API responde em `http://localhost:8080`.

## Build e testes

```powershell
.\mvnw.cmd clean verify
```

- Relatório de cobertura: `target\site\jacoco\index.html`. O build falha se a cobertura de linhas for menor que 80%.
- Cobre: domínio (unitário puro), casos de uso (fakes em memória), arquitetura (ArchUnit), contexto Spring com PostgreSQL via Testcontainers, outbox/relay/consumidores (incluindo cenários de falha do Kafka), adapters JPA e API (`@WebMvcTest` + E2E HTTP).

## Docker e Docker Compose

O `docker-compose.yaml` sobe PostgreSQL 16, Kafka (modo KRaft) e a aplicação (`app`, profile `docker`).

```powershell
docker compose up -d --build     # sobe tudo: API em http://localhost:8080
docker compose ps                # postgres, kafka e app devem ficar "healthy"
docker compose down              # para (acrescente -v para apagar o volume do PostgreSQL)
```

Rede do Kafka: containers usam `kafka:29092`; o host usa `localhost:9092`.

Imagem: `Dockerfile` multi-stage (build com JDK 21 e `mvnw`, execução em JRE 21 Alpine, usuário sem privilégios; testes não rodam no build, apenas em `mvnw verify`).

## API: Swagger e endpoints

| Recurso | URL |
|---|---|
| **Swagger UI** | **http://localhost:8080/swagger-ui.html** |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/api/v1/departments` | Cria departamento |
| `POST` | `/api/v1/positions` | Cria cargo |
| `POST` | `/api/v1/employees` | Cria colaborador |
| `GET` | `/api/v1/employees?page=0&size=20` | Lista colaboradores (paginado) |
| `GET` | `/api/v1/employees/search?department=RH` | Busca colaboradores por departamento |
| `DELETE` | `/api/v1/employees/{id}` | Inativa colaborador (soft delete) |

<details>
<summary>Regras de negócio e códigos de erro (detalhes)</summary>

**Departamentos** — `name` obrigatório (ausente/branco: 400; >120 chars: 422); `costCenterCode` obrigatório (ausente/branco: 400; >30 chars: 422); nome duplicado: 409 (`DEPARTMENT_NAME_ALREADY_IN_USE`).

**Cargos** — `title` obrigatório (ausente/branco: 400; >120 chars: 422); `level` obrigatório, aceita `JUNIOR`/`PLENO`/`SENIOR` (case-insensitive); valor desconhecido: 422.

**Colaboradores** — `name`, `email` obrigatórios (400 se ausentes/brancos); `name` até 150 chars; `email` validado e normalizado em minúsculas; nasce com `status=ACTIVE`; e-mail duplicado (mesmo com outra caixa): 409 (`EMPLOYEE_EMAIL_ALREADY_IN_USE`); criação gera `EmployeeCreatedEvent` no outbox. Departamento/cargo são referenciados por id **ou** por nome (REQ-16, aditivo — ver seção "Criar colaborador por nome" abaixo): `departmentId`/`positionId` inexistente: 422 (`DEPARTMENT_NOT_FOUND`/`POSITION_NOT_FOUND`); nem id nem nome informado: 400 (`DEPARTMENT_REFERENCE_REQUIRED`/`POSITION_REFERENCE_REQUIRED`); `positionTitle` sem `positionLevel`: 400 (`POSITION_LEVEL_REQUIRED`).

**Listar/buscar/inativar** — listagem paginada base zero, ordenada por `createdAt` e `id` (`size` entre 1 e 100); listagem e busca trazem também `departmentName`, `positionTitle` e `positionLevel` já resolvidos (REQ-17, aditivo; ids continuam presentes); `search` sem `department`: 400 (`DEPARTMENT_FILTER_REQUIRED`); departamento sem colaboradores ou inexistente: 200 com lista vazia; `DELETE` inativa e gera `EmployeeStatusChangedEvent`; id inexistente: 404 (`EMPLOYEE_NOT_FOUND`); colaborador já inativo: 204 sem novo evento.

Todas as respostas de erro seguem o padrão `ProblemDetail` (RFC 7807).
</details>

## Exemplos de chamadas

> No PowerShell, use `curl.exe` (não o alias `curl`) e **aspas duplas sem escape dentro de aspas simples** no `--data` — escapar com `\"` quebra o JSON e é a causa mais comum de falha. Os blocos abaixo funcionam tanto no PowerShell quanto no Bash/macOS/Linux (ajuste só a quebra de linha: `` ` `` no PowerShell, `\` no Bash).
>
> A flag `-i` no final de alguns comandos inclui os **headers** da resposta HTTP na saída (status, `Location` etc.), além do corpo. É assim que você pega o `id` do recurso criado (endpoints de criação devolvem `201` sem corpo, só com `Location`).

### 1. Criar departamento

```powershell
curl.exe --location 'http://localhost:8080/api/v1/departments' `
  --header 'Content-Type: application/json' `
  --data '{
    "name": "RH",
    "costCenterCode": "CC-100"
  }' -i
```

**Resposta** `201 Created` (sem corpo; o id vem no header):

```http
HTTP/1.1 201
Location: /api/v1/departments/3f1c9e2a-7b3b-4b7a-9c1d-6a2f6e0b1a10
```

### 2. Criar cargo

```powershell
curl.exe --location 'http://localhost:8080/api/v1/positions' `
  --header 'Content-Type: application/json' `
  --data '{
    "title": "Analista de RH",
    "level": "PLENO"
  }' -i
```

**Resposta** `201 Created`:

```http
HTTP/1.1 201
Location: /api/v1/positions/9a0b1c2d-3e4f-4a5b-8c6d-7e8f9a0b1c2d
```

### 3. Criar colaborador (por nome — recomendado)

> ℹ️ Como ainda não existe `GET /api/v1/departments`/`GET /api/v1/positions` para listar esses recursos, a forma mais simples de criar um colaborador é referenciar o departamento e o cargo **pelo nome**, sem precisar guardar nenhum id (REQ-16, aditivo). `departmentName` funciona sozinho (nome é único); `positionTitle` precisa vir **junto** com `positionLevel`, porque título sozinho não é único no schema (pode haver "Analista de RH" `JUNIOR` e `PLENO`).

```powershell
curl.exe --location 'http://localhost:8080/api/v1/employees' `
  --header 'Content-Type: application/json' `
  --data '{
    "name": "Ana Souza",
    "email": "ana.souza@example.com",
    "departmentName": "RH",
    "positionTitle": "Analista de RH",
    "positionLevel": "PLENO"
  }' -i
```

**Resposta** `201 Created`:

```http
HTTP/1.1 201
Location: /api/v1/employees/55e9e6a0-1234-4abc-9def-0a1b2c3d4e5f
```

| Erro | Quando |
|---|---|
| `422 DEPARTMENT_NOT_FOUND` / `POSITION_NOT_FOUND` | nome informado não existe |
| `400 DEPARTMENT_REFERENCE_REQUIRED` | nem `departmentId` nem `departmentName` informados |
| `400 POSITION_REFERENCE_REQUIRED` | nem `positionId` nem `positionTitle` informados |
| `400 POSITION_LEVEL_REQUIRED` | `positionTitle` enviado sem `positionLevel` |

### 3b. Criar colaborador por id (forma original, REQ-03)

> Se você já tem os ids em mãos (por exemplo, guardados do `Location` dos passos 1 e 2), pode usá-los diretamente. Quando o id vier preenchido, ele tem prioridade sobre o nome.

```powershell
curl.exe --location 'http://localhost:8080/api/v1/employees' `
  --header 'Content-Type: application/json' `
  --data '{
    "name": "Ana Souza",
    "email": "ana.souza@example.com",
    "departmentId": "3f1c9e2a-7b3b-4b7a-9c1d-6a2f6e0b1a10",
    "positionId": "9a0b1c2d-3e4f-4a5b-8c6d-7e8f9a0b1c2d"
  }' -i
```

**Resposta** `201 Created` — mesmo resultado do exemplo anterior.

### 4. Listar colaboradores (paginado)

```powershell
curl.exe --location 'http://localhost:8080/api/v1/employees?page=0&size=20'
```

**Resposta** `200 OK`:

```json
{
  "content": [
    {
      "id": "55e9e6a0-1234-4abc-9def-0a1b2c3d4e5f",
      "name": "Ana Souza",
      "email": "ana.souza@example.com",
      "departmentId": "3f1c9e2a-7b3b-4b7a-9c1d-6a2f6e0b1a10",
      "departmentName": "RH",
      "positionId": "9a0b1c2d-3e4f-4a5b-8c6d-7e8f9a0b1c2d",
      "positionTitle": "Analista de RH",
      "positionLevel": "PLENO",
      "status": "ACTIVE",
      "createdAt": "2026-01-10T12:00:00Z"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1
}
```

### 5. Buscar colaboradores por departamento

```powershell
curl.exe --location 'http://localhost:8080/api/v1/employees/search?department=RH'
```

**Resposta** `200 OK` (lista, vazia se o departamento não tiver colaboradores):

```json
[
  {
    "id": "55e9e6a0-1234-4abc-9def-0a1b2c3d4e5f",
    "name": "Ana Souza",
    "email": "ana.souza@example.com",
    "departmentId": "3f1c9e2a-7b3b-4b7a-9c1d-6a2f6e0b1a10",
    "positionId": "9a0b1c2d-3e4f-4a5b-8c6d-7e8f9a0b1c2d",
    "status": "ACTIVE",
    "createdAt": "2026-01-10T12:00:00Z"
  }
]
```

### 6. Inativar colaborador

```powershell
curl.exe --location --request DELETE 'http://localhost:8080/api/v1/employees/55e9e6a0-1234-4abc-9def-0a1b2c3d4e5f' -i
```

**Resposta** `204 No Content` (id inexistente devolve `404`; repetir a chamada também devolve `204`, sem novo evento).

### Exemplo de erro (`ProblemDetail`, RFC 7807)

```powershell
curl.exe --location 'http://localhost:8080/api/v1/employees/search' -i
```

**Resposta** `400 Bad Request`:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "O parâmetro 'department' é obrigatório",
  "code": "DEPARTMENT_FILTER_REQUIRED"
}
```

O `id` de cada recurso vem no cabeçalho `Location` da resposta `201`. Script de fumaça pronto com toda a sequência (sucesso e erro): `.\smoke-demo.ps1`.

## Eventos assíncronos (Outbox + Kafka)

Os casos de uso **nunca publicam no Kafka diretamente**. O fluxo é:

1. Ao criar/alterar um agregado, o evento de domínio é serializado e gravado em `outbox_event` **na mesma transação** do agregado. Se a gravação do outbox falhar, o agregado também sofre rollback.
2. O **`OutboxRelay`** lê periodicamente os eventos pendentes (`published_at IS NULL`), em lotes ordenados por `created_at, id`, com `FOR UPDATE SKIP LOCKED` (seguro para múltiplas instâncias). Publica no tópico `hr.<agregado>.v1` (ex.: `hr.employee.v1`) com `key = aggregateId` e só marca `published_at` após a confirmação do Kafka. Entrega **at-least-once**.
3. Dois **consumidores internos** independentes leem `hr.employee.v1`:
   - **Logging** (`hr-employee-logger`): loga `eventId`, `eventType`, `aggregateId`, `version`, `occurredAt` (sem PII).
   - **Histórico** (`hr-employee-history`): grava em `employee_events` via `INSERT ... ON CONFLICT (id) DO NOTHING` (idempotente, sem duplicar em reentregas).

Envelope do evento:

```json
{"eventId":"uuid","eventType":"EmployeeCreated","version":1,
 "occurredAt":"2026-01-10T12:00:00Z","aggregateId":"uuid",
 "data":{"name":"Ana Souza","email":"ana@example.com","departmentId":"uuid","positionId":"uuid"}}
```

Principais propriedades de configuração:

| Propriedade | Padrão | Descrição |
|---|---|---|
| `hr.outbox.relay.enabled` | `true` | Liga o agendador do relay |
| `hr.outbox.poll-interval` | `1000` | Intervalo entre ciclos (ms) |
| `hr.outbox.batch-size` | `50` | Máximo de eventos por ciclo |
| `hr.outbox.send-timeout` | `5s` | Timeout de confirmação do Kafka |
| `hr.consumers.enabled` | `true` | Liga os consumidores internos |

## Observabilidade

- `GET /actuator/health` (+ `/health/liveness`, `/health/readiness`), `/actuator/metrics`, `/actuator/prometheus`.

| Endpoint | URL |
|---|---|
| Health check | http://localhost:8080/actuator/health |
| Métricas | http://localhost:8080/actuator/metrics |
| Prometheus | http://localhost:8080/actuator/prometheus |

- Logs estruturados em JSON (`logstash`); eventos de relay/consumidores trazem `eventId` e `aggregateId` sem dados pessoais.

## Qualidade e guardrails

Gate de cada task e do CI: `.\mvnw.cmd clean verify` (testes, `ArchitectureTest` e cobertura de linhas >= 80%).

| Guardrail | O que impede | Onde |
|---|---|---|
| ArchUnit | Acoplamento indevido e regra de negócio fora do lugar | `ArchitectureTest` |
| Migration imutável | PR que altera/apaga migration existente | `infra/ai/guardrails/check-migrations.ps1` |
| Evals do kit | Skill/task/doc quebrados | `infra/ai/evals/check-kit.ps1` |
| Autoteste dos guardrails | Garante que os scripts acima falham quando deveriam | `infra/ai/guardrails/tests.ps1` |
| Diário do kit | `AI_USAGE.md` sem as 10 seções | `infra/ai/check-ai-usage.ps1` |
| Segredos | Credenciais vazadas no histórico | gitleaks (`ci.yml`) |
| Evidências | Task sem registro sanitizado | `docs/ai-sessions/` + checklist do PR |

```powershell
powershell -File infra/ai/guardrails/tests.ps1
powershell -File infra/ai/guardrails/check-migrations.ps1 -Base origin/main
powershell -File infra/ai/evals/check-kit.ps1
```

## Kit de IA e skills

Engenharia com agentes (SDD + TDD + RDD). Documentação completa do kit de skills em [`infra/ai/README.md`](infra/ai/README.md). Diário de engenharia com agentes: **[`AI_USAGE.md`](AI_USAGE.md)**.