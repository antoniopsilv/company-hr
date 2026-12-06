# ADR-0005: Versão do Spring Boot
Status: aceito

## Contexto
O `pom.xml` usava Boot 4.2.0 com springdoc 2.6.0 e Testcontainers BOM 1.20.4. O springdoc 2.x e o Testcontainers 1.x são alinhados ao Boot 3.x; o Boot 4 modularizou os starters e exigiria springdoc 3.x e Testcontainers 2.x (artefatos renomeados).

## Opções
A) Boot 3.5.x estável (menor risco; ecossistema alinhado). B) Boot 4.x com springdoc 3.x e Testcontainers 2.x.

## Decisão
Opção A: Spring Boot 3.5.16 (parent), springdoc 2.8.17, Testcontainers gerenciado pelo Boot (BOM fixo removido). Motivo: versões de springdoc e Testcontainers alinhadas ao Boot, menos artefatos a migrar e documentação estável para a defesa do projeto. Reavaliar Boot 4 quando o ecossistema estiver estável.
Consequência: o starter de teste e o Jackson seguem a linha 3.x (Jackson 2).

