# KIT — Skills, recortes e evolução

## Skills

### spec-driven-feature
- **Problema / por quê:** Agente codifica sem spec.
- **Recorte:** Orquestra o fluxo; não gera código.
- **Conecta com:** architect, todas.
- **Evolução:** Novo tipo de artefato -> novo template.

### readme-driven-development
- **Problema / por quê:** Docs desatualizados, comportamento vago.
- **Recorte:** Só RDD (passo 0 de toda task).
- **Conecta com:** spec, test-strategy.
- **Evolução:** Se virar contrato OpenAPI-first, absorver.

### hexagonal-module
- **Problema / por quê:** Camadas/pacotes inconsistentes.
- **Recorte:** Esqueleto e regras de camada.
- **Conecta com:** ADR-0001, ArchitectureTest.
- **Evolução:** Novas regras ArchUnit entram aqui.

### domain-modeling
- **Problema / por quê:** Modelo anêmico, framework no domínio.
- **Recorte:** Regra de negócio separada do esqueleto (ritmos diferentes).
- **Conecta com:** hexagonal-module.
- **Evolução:** Novos VOs/padrões de agregado.

### outbox-kafka-event
- **Problema / por quê:** Dual-write, duplicatas.
- **Recorte:** Outbox+relay+consumidor juntos (acoplados).
- **Conecta com:** ADR-0002, spec §evento.
- **Evolução:** Troca para CDC -> reescrever só esta skill.

### flyway-migration
- **Problema / por quê:** Schema fora do Flyway.
- **Recorte:** Risco próprio (imutabilidade).
- **Conecta com:** ADR-0003.
- **Evolução:** Estratégia expand/contract.

### test-strategy
- **Problema / por quê:** Testes fracos/sem container.
- **Recorte:** TDD + pirâmide + cobertura.
- **Conecta com:** todas.
- **Evolução:** Mutation testing quando maduro.

### pr-review-checklist
- **Problema / por quê:** Revisão inconsistente.
- **Recorte:** Checklist único p/ humano e agente.
- **Conecta com:** reviewer.
- **Evolução:** Cada incidente vira item.

## Considerei e NÃO criei

- `api-rest`: poucos endpoints; está em hexagonal-module.
- `observability`: configuração única (T10), ADR basta.
- `security`/authn: fora do escopo (PRD); SECURITY.md cobre dados e permissões.
- Skill por módulo: duplicaria hexagonal-module.

## Agentes (papéis) x Skills (conhecimento)

Agents definem QUEM faz e com quais permissões; skills definem COMO em um tema. Tasks definem O QUÊ.

## Registro de evolução (preencher durante o uso)


### <AAAA-MM-DD> — <skill>
- **O que falhou na v1:** <descrição>
- **Ajuste:** <o que mudou>
