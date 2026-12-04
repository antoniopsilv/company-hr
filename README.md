# Diário de engenharia com agentes

## 1. Setup

### Para realizar o desenvolvimento do Projeto utilizei: 

### a) IDE SpringTools versão 5.4.0 (STS) - Gosto do STS pois entendo que ajuda pela integração com projeto Spring
    b) Usei o pacote Java 17 considerando usar os recursos Record e eventualmente recursos Lambda com swich (case) (Java17)
	c) Swagger com SpringDoc
	d) Claude | Cursor


## 2. Divisão do trabalho

### Iniciei o projeto na criação do pacote conforme padrão de Arquitetura Hexagonal

br.com.company.hr
├── employee
	├── domain
	│   ├── model
	│   └── exception
	├── application
	├── infrastructure
	└── interfaces
