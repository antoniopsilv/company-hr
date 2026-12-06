# ADR-0002: Kafka com Transactional Outbox
Status: aceito

## Contexto
Publicar no Kafka dentro do use case causa dual-write (estado salvo sem evento, ou o inverso).

## Decisão
Use cases gravam eventos em `outbox_event` na mesma transação do agregado. Um relay agendado (`@Scheduled`, `FOR UPDATE SKIP LOCKED`) publica no Kafka e marca `published_at`. Entrega at-least-once; consumidores idempotentes (`employee_events.id = eventId`). Kafka (não MQ).

## Alternativas
Spring `@Async` (perde eventos em crash); publicação direta (dual-write); CDC/Debezium (infra extra para o escopo).

## Consequências
+ Sem perda de eventos. - Latência de polling; duplicatas possíveis (tratadas).

