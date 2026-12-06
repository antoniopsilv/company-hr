# T10 — Container e observabilidade
Spec: NFR-01   Skill: —   Depende de: T09
## RDD
- README §Docker: `docker compose up`, rodar com/sem container.
## Ciclo
| # | RED | GREEN |
|---|---|---|
| 1 | IT: `/actuator/health` e `/actuator/prometheus` respondem 200 | exposição no `application.yml` |
| 2 | smoke: log em JSON com `eventId` | logging estruturado (Boot `logging.structured.format.console`) |
| 3 | `docker build` + `docker compose up` saudáveis | Dockerfile multi-stage + serviço `app` no compose (perfil `docker`) |
## DoD
Compose sobe tudo e `POST /api/v1/employees` funciona.

