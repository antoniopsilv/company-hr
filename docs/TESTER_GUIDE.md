# Guia rápido para teste do company-hr

Guia objetivo para subir o ambiente e testar a API manualmente (Swagger ou linha de comando).

## 1. Subir o ambiente

Opção mais simples — tudo em container (PostgreSQL + Kafka + API):

```powershell
docker compose up -d --build
docker compose ps        # espere postgres, kafka e app ficarem "healthy"
```

Parar tudo:

```powershell
docker compose down          # mantém os dados
docker compose down -v       # apaga também o volume do PostgreSQL
```

Alternativa (rodar a API localmente, só a infra em container):

```powershell
docker compose up -d postgres kafka
.\mvnw.cmd spring-boot:run
```

## 2. URLs de acesso

| Recurso | URL |
|---|---|
| Swagger UI (docs interativas) | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Health check | http://localhost:8080/actuator/health |
| Métricas | http://localhost:8080/actuator/metrics |
| Prometheus | http://localhost:8080/actuator/prometheus |

> Pela Swagger UI dá para montar o JSON, clicar em "Try it out" e executar cada endpoint sem precisar de terminal.

## 3. Endpoints da API

Base: `http://localhost:8080`

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/v1/departments` | Cria departamento |
| POST | `/api/v1/positions` | Cria cargo |
| POST | `/api/v1/employees` | Cria colaborador |
| GET | `/api/v1/employees?page=0&size=20` | Lista colaboradores (paginado) |
| GET | `/api/v1/employees/search?department=RH` | Busca colaboradores por departamento |
| DELETE | `/api/v1/employees/{id}` | Inativa colaborador (soft delete) |

## 4. Exemplos de requisição (PowerShell / curl.exe)

### 4.1 Criar departamento

```powershell
curl.exe -s -X POST http://localhost:8080/api/v1/departments `
  -H "Content-Type: application/json" `
  -d '{\"name\":\"RH\",\"costCenterCode\":\"CC-100\"}' -i
```

Resposta esperada: `201 Created` e o `id` do departamento no cabeçalho `Location`.

### 4.2 Criar cargo

```powershell
curl.exe -s -X POST http://localhost:8080/api/v1/positions `
  -H "Content-Type: application/json" `
  -d '{\"title\":\"Analista de RH\",\"level\":\"PLENO\"}' -i
```

`level` aceita `JUNIOR`, `PLENO` ou `SENIOR` (maiúsculo ou minúsculo).

### 4.3 Criar colaborador

```powershell
curl.exe -s -X POST http://localhost:8080/api/v1/employees `
  -H "Content-Type: application/json" `
  -d '{\"name\":\"Ana Souza\",\"email\":\"ana@example.com\",\"departmentId\":\"<id-do-departamento>\",\"positionId\":\"<id-do-cargo>\"}' -i
```

Use os ids obtidos no `Location` dos passos 4.1 e 4.2.

### 4.4 Listar colaboradores (paginado)

```powershell
curl.exe -s "http://localhost:8080/api/v1/employees?page=0&size=20"
```

### 4.5 Buscar colaboradores por departamento

```powershell
curl.exe -s "http://localhost:8080/api/v1/employees/search?department=RH"
```

### 4.6 Inativar colaborador

```powershell
curl.exe -s -X DELETE http://localhost:8080/api/v1/employees/<id-do-colaborador> -i
```

Resposta esperada: `204 No Content`. Repetir a chamada também retorna `204` (idempotente, não gera novo evento).

## 5. Script de fumaça (end-to-end automático)

Já existe um script pronto que executa toda a sequência acima e mostra os resultados, incluindo casos de erro (duplicado, não encontrado, etc.):

```powershell
.\smoke-demo.ps1
```

## 6. Casos de erro úteis para teste

| Cenário | Resposta |
|---|---|
| Campo obrigatório ausente/em branco | `400 Bad Request` |
| Texto acima do limite de caracteres | `422 Unprocessable Entity` |
| Nome de departamento duplicado | `409 Conflict` (`DEPARTMENT_NAME_ALREADY_IN_USE`) |
| E-mail de colaborador duplicado (mesmo com caixa diferente) | `409 Conflict` (`EMPLOYEE_EMAIL_ALREADY_IN_USE`) |
| `departmentId`/`positionId` inexistente | `422 Unprocessable Entity` |
| `search` sem o parâmetro `department` | `400 Bad Request` (`DEPARTMENT_FILTER_REQUIRED`) |
| `DELETE` em colaborador inexistente | `404 Not Found` (`EMPLOYEE_NOT_FOUND`) |

Todas as respostas de erro seguem o padrão `ProblemDetail` (RFC 7807), com `type`, `title`, `status` e `detail`.

## 7. Dica

Para gerar um JSON correto sem escapar aspas manualmente, use o Swagger UI (`http://localhost:8080/swagger-ui.html`) em vez do terminal: lá dá para ver o schema de cada request, preencher os campos e executar diretamente.
