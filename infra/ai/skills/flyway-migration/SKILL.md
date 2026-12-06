---
name: flyway-migration
description: Use ao alterar schema, índices ou tabelas.
---
## Regras
- Nova migration: `src/main/resources/db/migration/V<n+1>__descricao_snake.sql`.
- Nunca editar migration existente (checksum). Corrigir com nova versão.
- `ddl-auto: validate`; entidade JPA deve casar com o schema.
- Mudança compatível (expand/contract): adicionar nullable -> backfill -> constraint em versão seguinte.
- Índice para toda coluna usada em filtro (`department_id`, etc.).
- Não colocar dados reais em seeds.

## Definition of Done
Testcontainers sobe Postgres, Flyway aplica tudo do zero e `validate` passa.

