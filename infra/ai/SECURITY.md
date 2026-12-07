# Segurança do kit

## Dados que NUNCA chegam ao modelo

- Nomes/e-mails/documentos reais de colaboradores; dumps ou queries de produção.
- Credenciais, tokens, `.env`, chaves, connection strings reais.
- Payloads reais do outbox/Kafka e logs com PII.
- Fixtures: apenas dados sintéticos (`@example.com`, nomes fictícios).

## Permissões do agente

### Editar `src/`, `docs/`, `infra/ai/`, `README.md`
- **Permitido:** Sim.

### Rodar `mvnw verify`, Testcontainers
- **Permitido:** Sim.

### Editar migration já mergeada
- **Permitido:** Não.

### Alterar `pom.xml`, CI, Dockerfile
- **Permitido:** Somente com ADR/task explícita.

### Ler `.env`/segredos, acessar rede além do Maven
- **Permitido:** Não.

### Push na `main`, merge de PR
- **Permitido:** Não.

### Ler ou editar `AI_USAGE.md` (diário humano, raiz)
- **Permitido:** Não.

## Salvaguardas automáticas

### ArchUnit
- **Por quê:** Skill orienta, mas não impede; o teste quebra o build se `domain` importar framework ou camadas se cruzarem.

### JaCoCo >= 80%
- **Por quê:** Agente tende a gerar código sem teste; o gate é objetivo.

### Flyway validate + migration imutável
- **Por quê:** Evita drift de schema e edição de histórico (checksum).

### gitleaks
- **Por quê:** Segredo vazado em commit/sessão exportada.

### Evals do kit (`infra/ai/evals/`)
- **Por quê:** Skills/tasks apodrecem; detecta links, IDs e seções quebrados.

### `check-ai-usage.ps1`
- **Por quê:** Garante as 10 seções do diário.

### CI obrigatório + revisão humana
- **Por quê:** Nenhuma barreira isolada basta; humano aprova e faz o merge.
