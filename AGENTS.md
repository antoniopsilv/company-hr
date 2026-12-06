# company-hr: convenções para agentes e devs

- Pacote base: br.com.company.hr; módulos: employee, department, position
- Camadas por módulo: domain, application, infrastructure, interfaces
- domain não importa Spring, JPA, Kafka ou Jackson (imposto pelo ArchitectureTest)
- Schema só muda via Flyway em src/main/resources/db/migration (V<n>__descricao.sql)
- Eventos publicados via Transactional Outbox, nunca direto no use case
- Todo novo caso de uso exige teste unitário; todo adapter exige teste de integração (Testcontainers)