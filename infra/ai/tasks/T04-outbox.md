# T04 — Outbox (gravação transacional)
Spec: REQ-12, AC-05   Skill: outbox-kafka-event   Depende de: T03
## RDD
- README §Eventos: tópico, envelope, exemplo.
## Ciclo TDD
| # | AC | RED | GREEN |
|---|---|---|---|
| 1 | REQ-12 | unit: `OutboxRecorder` serializa eventos do agregado no envelope e limpa `pullEvents` | porta `EventOutbox` (application) |
| 2 | AC-05 | IT: falha ao gravar outbox -> rollback do employee | adapter JPA `outbox_event` + mapeamento Jackson (infrastructure) |
## DoD
verify verde; domain sem Jackson.

