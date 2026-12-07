# SPEC — company-hr (v1)

Fonte da verdade. Testes citam o ID (`@DisplayName("AC-03: ...")`).

## Modelo
- Employee(id, name<=150, email único, departmentId, positionId, status ACTIVE|INACTIVE, createdAt)
- Department(id, name único<=120, costCenterCode<=30)
- Position(id, title<=120, level JUNIOR|PLENO|SENIOR)

## Requisitos
| ID | Requisito |
|---|---|
| REQ-01 | `POST /api/v1/departments` {name, costCenterCode} -> 201 + Location |
| REQ-02 | `POST /api/v1/positions` {title, level} -> 201 + Location |
| REQ-03 | `POST /api/v1/employees` {name, email, departmentId, positionId} -> 201 |
| REQ-04 | `GET /api/v1/employees` paginado (`page`,`size`) |
| REQ-05 | `GET /api/v1/employees/search?department=RH` filtra por nome do departamento |
| REQ-06 | `DELETE /api/v1/employees/{id}` inativa (soft delete) -> 204 |
| REQ-10 | Criar colaborador gera `EmployeeCreatedEvent` |
| REQ-11 | Inativar gera `EmployeeStatusChangedEvent` (ACTIVE->INACTIVE) |
| REQ-12 | Eventos gravados em `outbox_event` na MESMA transação do agregado |
| REQ-13 | Relay publica outbox no Kafka (tópico `hr.employee.v1`, key=aggregateId) e marca `published_at` |
| REQ-14 | Consumidor A: log estruturado do evento |
| REQ-15 | Consumidor B: insere em `employee_events` com id = eventId (idempotente) |
| REQ-07 | Colaborador nasce com `status=ACTIVE` e `createdAt` injetado (relógio) |
| REQ-08 | E-mail validado (formato) e normalizado em minúsculas; inválido -> 422 |
| REQ-09 | `search` sem o parâmetro `department` -> 400 `ProblemDetail` |
| REQ-16 | `POST /api/v1/employees` aceita, de forma alternativa e aditiva aos ids: `departmentName` (nome é único) e `positionTitle`+`positionLevel` juntos (título sozinho não é único); id tem prioridade quando ambos vierem |
| REQ-17 | `GET /api/v1/employees` e `GET /api/v1/employees/search` devolvem, além dos ids (aditivo), `departmentName`, `positionTitle` e `positionLevel` já resolvidos; a resolução é feita em lote (uma consulta por tipo de referência por página/lista, sem N+1) |
| NFR-01 | Cobertura >= 80%; Actuator health/metrics/prometheus; logs JSON |

## Critérios de aceite
- AC-01 (REQ-01): nome duplicado -> 409.
- AC-02 (REQ-03): e-mail duplicado -> 409; department/position inexistente -> 422.
- AC-03 (REQ-06): id inexistente -> 404; já inativo -> 204 sem novo evento.
- AC-04 (REQ-05): departamento sem colaboradores -> 200 lista vazia.
- AC-05 (REQ-12): falha ao gravar outbox faz rollback do colaborador.
- AC-06 (REQ-15): evento reentregue não duplica linha em `employee_events`.
- AC-07 (REQ-13): se o Kafka estiver fora, evento permanece pendente e sai quando voltar.
- AC-08 (validação): corpo inválido -> 400 `ProblemDetail`.
- AC-09 (REQ-07): colaborador criado tem status ACTIVE.
- AC-10 (REQ-08): e-mail malformado -> 422; `A@X.com` e `a@x.com` são o mesmo e-mail (409).
- AC-11 (REQ-09): `GET /employees/search` sem `department` -> 400.
- AC-12 (REQ-16): `departmentName`/`positionTitle`+`positionLevel` inexistentes -> 422, mesmos códigos `DEPARTMENT_NOT_FOUND`/`POSITION_NOT_FOUND` do AC-02.
- AC-13 (REQ-16): nem `departmentId` nem `departmentName` informados -> 400 `DEPARTMENT_REFERENCE_REQUIRED`; nem `positionId` nem `positionTitle` -> 400 `POSITION_REFERENCE_REQUIRED`; `positionTitle` sem `positionLevel` -> 400 `POSITION_LEVEL_REQUIRED` (título sozinho não é único no schema).
- AC-14 (REQ-17): listagem e busca devolvem `departmentName`, `positionTitle` e `positionLevel` preenchidos a partir dos ids do colaborador.
- AC-15 (REQ-17): listagem resolve departamentos e cargos em lote (uma consulta por tipo de referência, não uma por colaborador).


## Contrato de evento (envelope JSON, v1)
```json
{"eventId":"uuid","eventType":"EmployeeCreated|EmployeeStatusChanged","version":1,
 "occurredAt":"ISO-8601","aggregateId":"uuid","data":{}}
```
- Created.data: name, email, departmentId, positionId.
- StatusChanged.data: previous, current.
Evolução: só adicionar campos opcionais; quebra exige `version` nova e novo tópico.

## Erros
Todos via RFC 7807 `ProblemDetail`. DomainException -> 422; NotFound -> 404; Conflict -> 409.

