---
name: outbox-kafka-event
description: Use ao criar/alterar eventos de domínio, outbox, relay Kafka ou consumidores.
---
## Fluxo
agregado registra evento -> use case salva agregado + `outbox_event` (mesma transação) -> relay lê pendentes (`SKIP LOCKED`), publica no Kafka (tópico `hr.<agregado>.v1`, key=aggregateId), marca `published_at` -> consumidores idempotentes.

## Regras
- Use case NUNCA usa `KafkaTemplate`. Só o relay (infrastructure).
- Porta `EventPublisher` na application; adapter Kafka na infrastructure.
- Envelope conforme `docs/spec.md §Contrato de evento`; Jackson só em infrastructure.
- Consumidor: `employee_events.id = eventId`; `ON CONFLICT DO NOTHING`.
- At-least-once: assumir duplicata; não confiar em ordem global (só por key).
- Evolução: campo novo opcional; quebra -> `version` nova + novo tópico.
- Logs estruturados com `eventId`, `aggregateId`; sem PII (não logar e-mail).

## Definition of Done
Teste unitário do use case; IT outbox (Postgres); IT relay -> consumidor (Postgres + Kafka Testcontainers) cobrindo AC-05, AC-06, AC-07.

