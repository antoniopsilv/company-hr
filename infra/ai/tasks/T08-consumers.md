# T08 — Consumidores internos
Spec: REQ-14, REQ-15, AC-06   Skill: outbox-kafka-event, flyway-migration   Depende de: T07
## RDD
- README §Eventos: consumidores, idempotência e `employee_events`.
## Ciclo TDD
| # | AC | RED | GREEN |
|---|---|---|---|
| 1 | REQ-15 | unit: `RecordEmployeeEventUseCase` grava histórico | use case + porta `EmployeeEventStore` |
| 2 | AC-06 | IT: mesmo eventId 2x -> 1 linha | `ON CONFLICT DO NOTHING` |
| 3 | REQ-14 | unit: log estruturado sem PII | `LoggingEventConsumer` |
| 4 | REQ-15 | IT E2E: criar employee -> outbox -> Kafka -> `employee_events` (Awaitility) | `@KafkaListener` |
## DoD
verify verde.

