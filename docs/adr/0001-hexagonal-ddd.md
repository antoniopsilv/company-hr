# ADR-0001: DDD + Arquitetura Hexagonal por módulo
Status: aceito

## Contexto
O serviço crescerá com novos módulos e integrações.

## Decisão
Módulos `employee`, `department`, `position`, cada um com `domain`, `application`, `infrastructure`, `interfaces`. Domínio sem Spring/JPA/Kafka/Jackson. Portas (interfaces) no domínio ou na application; adapters em infrastructure. Referência entre agregados somente por ID.

## Consequências
+ Testabilidade e baixo acoplamento. - Mais classes (mapeadores). Imposto por `ArchitectureTest`.

