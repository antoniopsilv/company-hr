# KIT — Skills, recortes e evolução

| Skill | Problema / por quê | Recorte | Conecta com | Evolução |
|---|---|---|---|---|
| spec-driven-feature | Agente codifica sem spec | Orquestra o fluxo; não gera código | architect, todas | Novo tipo de artefato -> novo template |
| readme-driven-development | Docs desatualizados, comportamento vago | Só RDD (passo 0 de toda task) | spec, test-strategy | Se virar contrato OpenAPI-first, absorver |
| hexagonal-module | Camadas/pacotes inconsistentes | Esqueleto e regras de camada | ADR-0001, ArchitectureTest | Novas regras ArchUnit entram aqui |
| domain-modeling | Modelo anêmico, framework no domínio | Regra de negócio separada do esqueleto (ritmos diferentes) | hexagonal-module | Novos VOs/padrões de agregado |
| outbox-kafka-event | Dual-write, duplicatas | Outbox+relay+consumidor juntos (acoplados) | ADR-0002, spec §evento | Troca para CDC -> reescrever só esta skill |
| flyway-migration | Schema fora do Flyway | Risco próprio (imutabilidade) | ADR-0003 | Estratégia expand/contract |
| test-strategy | Testes fracos/sem container | TDD + pirâmide + cobertura | todas | Mutation testing quando maduro |
| pr-review-checklist | Revisão inconsistente | Checklist único p/ humano e agente | reviewer | Cada incidente vira item |

## Considerei e NÃO criei
- `api-rest`: poucos endpoints; está em hexagonal-module.
- `observability`: configuração única (T10), ADR basta.
- `security`/authn: fora do escopo (PRD); SECURITY.md cobre dados e permissões.
- Skill por módulo: duplicaria hexagonal-module.

## Agentes (papéis) x Skills (conhecimento)
Agents definem QUEM faz e com quais permissões; skills definem COMO em um tema. Tasks definem O QUÊ.

## Registro de evolução (preencher durante o uso)
| Data | Skill | O que falhou na v1 | Ajuste |
|---|---|---|---|

