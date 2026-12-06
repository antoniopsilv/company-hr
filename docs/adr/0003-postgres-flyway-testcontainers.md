# ADR-0003: PostgreSQL padrão, Flyway e Testcontainers
Status: aceito

## Decisão
PostgreSQL é o banco padrão (local e produção). H2 não é usado, pois o schema usa JSONB e índice parcial. Schema muda só via Flyway (`V<n>__descricao.sql`); migration já mergeada é imutável. Testes de adapter usam Testcontainers (Postgres e Kafka). `ddl-auto: validate`.

