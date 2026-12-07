---
name: hexagonal-module
description: Use ao criar ou estender um módulo (employee, department, position) com camadas domain/application/infrastructure/interfaces.
---
## Estrutura (pacote base `com.company.hr`)
```
<modulo>/domain          entidades, VOs, eventos, porta de repositório
<modulo>/application     use cases em subpacotes por caso (`create/`, `inactivate/`), com comando como record; `exception/`
<modulo>/infrastructure  adapters JPA (entity + mapper + SpringData), Kafka, outbox
<modulo>/interfaces      controller REST, DTO record, ProblemDetail
share/domain             AggregateRoot, DomainEvent, DomainException
share/application        ApplicationException, DomainEventPublisher
```
## Regras
- domain: Java puro; sem Spring/JPA/Kafka/Jackson.
- Entidade JPA separada do agregado; mapeamento explícito no adapter.
- Use case: `@Service` + `@Transactional` só em application; depende de portas.
- Controller só converte DTO <-> comando; sem regra de negócio.
- Referência entre agregados somente por ID tipado (`DepartmentId`). Se a API expõe uma forma
  alternativa de referenciar por atributo de negócio (ex.: nome), a resolução para o ID tipado
  acontece inteira no use case via porta de leitura adicional (`findByName`); o agregado nunca
  recebe o nome cru (REQ-16, T12).
- Use `record`, `Optional`, injeção por construtor; sem Lombok desnecessário.
- Rotas sob `/api/v1`.
- `ArchitectureTest` usa `allowEmptyShould(true)` e `withOptionalLayers(true)` para permitir camadas ainda vazias; regras novas seguem o mesmo padrão.

## Definition of Done
`ArchitectureTest` verde; teste unitário do use case (fakes in-memory); IT do adapter (Testcontainers).

