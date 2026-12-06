# PRD — company-hr

## Problema
O time de Gente & Gestão do banco precisa de um serviço para gerenciar colaboradores e a estrutura organizacional, e para notificar outros sistemas de forma assíncrona e desacoplada.

## Objetivos
- G1: CRUD mínimo de colaboradores, departamentos e cargos.
- G2: Publicar eventos de domínio de forma confiável (Outbox + Kafka).
- G3: Manter trilha de auditoria de mudanças (`employee_events`).
- G4: Permitir evolução por agentes de IA sem quebrar padrões (kit em `infra/ai`).

## Não-objetivos
Autenticação/autorização, folha de pagamento, UI, multi-tenant.

## Usuários
Sistemas internos do banco e analistas de RH (via API).

## Métricas de sucesso
- Cobertura >= 80% (JaCoCo) e `ArchitectureTest` verde.
- Zero evento perdido (outbox) e zero duplicata em `employee_events`.
- Nova feature entregue via skill sem violação de arquitetura.

## Restrições
Java 21, Spring Boot, JPA, PostgreSQL (padrão), Flyway, Kafka (não MQ), Docker.

