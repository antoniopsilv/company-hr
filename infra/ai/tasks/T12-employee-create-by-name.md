# T12 — Criar colaborador por nome (department/position)
Spec: REQ-16, AC-12, AC-13   Skill: hexagonal-module, domain-modeling   Depende de: T09

## RDD (primeiro)
- README §"Criar colaborador"/"Criar colaborador por nome": novo payload alternativo e tabela de erros.
- `docs/spec.md`: REQ-16 (aditivo) + AC-12/AC-13.

## Motivação
`POST /api/v1/employees` (T09) só aceitava `departmentId`/`positionId`. Operacionalmente, quem cria
o colaborador nem sempre tem os ids em mãos (não existe `GET /departments`/`GET /positions`).
REQ-16 permite resolver por nome **sem quebrar REQ-03**: os campos antigos continuam funcionando
exatamente como antes; nome é só uma forma alternativa de preencher a mesma referência.

## Ciclo TDD
| # | AC | RED (teste) | GREEN (código) |
|---|---|---|---|
| 1 | REQ-16 | unit: `departmentName` + `positionTitle`+`positionLevel` válidos -> resolve ids e salva | `CreateEmployeeUseCase` chama `DepartmentRepository.findByName` / `PositionRepository.findByTitleAndLevel` |
| 2 | REQ-16 | unit: id e nome juntos -> id tem prioridade (nome é ignorado) | resolução checa id primeiro |
| 3 | AC-12 | unit: nome inexistente -> 422 com os mesmos códigos do AC-02 (`DEPARTMENT_NOT_FOUND`/`POSITION_NOT_FOUND`) | reaproveita `DomainException` existente |
| 4 | AC-13 | unit: nem id nem nome (department/position) -> 400; `positionTitle` sem `positionLevel` -> 400 | `ApplicationException` (mesmo padrão de `SearchEmployeesUseCase`/`DEPARTMENT_FILTER_REQUIRED`) |
| 5 | AC-13 | IT (`@DataJpaTest`): `findByName`/`findByTitleAndLevel` nos adapters JPA (título repetido com nível diferente não confunde) | `DepartmentJpaAdapter`/`PositionJpaAdapter` + queries derivadas do Spring Data |
| 6 | REQ-16 | `@WebMvcTest`: corpo com `departmentName`/`positionTitle`+`positionLevel` -> 201 | `CreateEmployeeRequest` com campos opcionais + `EmployeeController` monta o command completo |

## Decisão de design: por que título + nível, e não só título
`position.title` **não é único** no schema (`V1__create_base_schema.sql`); `department.name` é
`UNIQUE`. Por isso `departmentName` sozinho resolve de forma determinística, mas `positionTitle`
exige `positionLevel` junto para não ser ambíguo. Nenhuma migration nova foi necessária (campos já
existem); se a regra de negócio mudar para exigir unicidade de `title`, ver skill `flyway-migration`
antes de alterar o schema (migration é imutável, só se cria uma nova versão).

## Arquivos (criar/alterar)
- `department/domain/DepartmentRepository.java` (+`findByName`), `department/infrastructure/persistence/*` (adapter + Spring Data).
- `position/domain/PositionRepository.java` (+`findByTitleAndLevel`), `position/infrastructure/persistence/*` (adapter + Spring Data).
- `employee/application/command/CreateEmployeeCommand.java` (campos novos + construtor de 4 args mantido para compatibilidade).
- `employee/application/usecase/CreateEmployeeUseCase.java` (resolução id-ou-nome).
- `employee/interfaces/rest/CreateEmployeeRequest.java`, `EmployeeController.java`.
- Testes: `CreateEmployeeUseCaseTest`, `EmployeeControllerTest`, `DepartmentJpaAdapterTest`, `PositionJpaAdapterTest`, e os fakes de `CreateDepartmentUseCaseTest`/`CreatePositionUseCaseTest` (assinatura de porta mudou).

## Definition of Done
- `mvnw verify` verde; `ArchitectureTest` verde; cobertura do pacote >= 80%.
- REQ-03 sem regressão: todas as chamadas antigas com só `departmentId`/`positionId` continuam 201 sem mudança de comportamento.
- Humano registra no `AI_USAGE.md` (template `ai-usage-entry.md`) se houve decisão ou intervenção; evidência em `docs/ai-sessions/`.
