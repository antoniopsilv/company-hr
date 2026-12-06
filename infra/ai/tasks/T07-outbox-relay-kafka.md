# T07 — Relay do outbox para o Kafka
Spec: REQ-13, AC-07   Skill: outbox-kafka-event   Depende de: T04
## RDD
- README §Eventos: comportamento do relay e configuração (`hr.outbox.poll-interval`).
## Ciclo TDD
| # | AC | RED | GREEN |
|---|---|---|---|
| 1 | REQ-13 | unit: publica pendentes e marca `published_at` (publisher fake) | `OutboxRelay` |
| 2 | AC-07 | unit: falha do publisher mantém pendente | tratamento de erro |
| 3 | REQ-13 | IT Postgres+Kafka: evento chega no tópico com key=aggregateId | `KafkaEventPublisher` |
| 4 | AC-07 | IT: Kafka indisponível e depois disponível, evento sai | retry |
## DoD
verify verde.

