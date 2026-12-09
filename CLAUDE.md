# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Contexto do projeto

Contexto do projeto

--Objetivo
Construir uma plataforma de gestão de condomínio com padrão de engenharia equivalente ao de uma Big Tech, usando o projeto como veículo de aprendizado prático e como produto evolutivo até virar aplicativo mobile para Android e iOS.

--Escopo funcional inicial

1. Reserva de áreas comuns com regras de disponibilidade e conflito de horários.
2. Avisos e comunicados para os moradores.
3. Chamados de manutenção com abertura, acompanhamento e histórico.
4. Assistente de IA que responde dúvidas sobre o regimento interno com base no documento real.
5. Novas funcionalidades previstas, com prioridade para a qualidade da construção antes da quantidade de telas.

--Diretrizes de construção
Priorizar arquitetura, modelagem de domínio, testes, observabilidade e processo de entrega como em time profissional. Cada decisão técnica deve ser justificada com trade offs explícitos, não apenas com preferência pessoal. O projeto deve ser incremental, com entregas pequenas e funcionais, e com documentação das escolhas de arquitetura.

Stack e trilha técnica
Backend em Java com Spring Boot, banco relacional como base principal e NoSQL onde fizer sentido, Docker no ambiente de desenvolvimento, cloud em AWS com foco em certificação, e estudo contínuo de arquitetura de sistemas e system design. Em IA, interesse em agentes, RAG, MCP, fine tuning e machine learning, com critério claro de onde usar IA no produto e onde usar solução determinística.

Frontend feito majoritariamente por você, onde eu possa escolher modelos de design utilizando inspirações da internet.

Tambem já tenho o dominio comprado para o sistema, sendo ele prediozen.com.br.


Critérios de decisão esperados do consultor

1. Indicar caminho tecnológico e não apenas alternativas.
2. Explicar impacto das escolhas no longo prazo.
3. Evitar complexidade prematura, mas sem cortar fundamentos necessários para escala.
4. Tratar o projeto como produto, com requisitos e usuários definidos.


## Layout

O projeto Maven fica em `prediozen/` (não na raiz). Rode todos os comandos de dentro dessa pasta. A raiz contém `.idea/`, `.claude/` e este arquivo. O repositório git fica na raiz (branch `main`); o `.gitignore` da raiz exclui `.idea/` e `.claude/settings.local.json`, e `prediozen/.gitignore` cobre o resto.

## Comandos

Requer JDK 25 e Docker em execução (dev e testes dependem de Postgres em container).

```powershell
cd prediozen
.\mvnw spring-boot:run          # sobe a app; o Postgres do compose.yaml é iniciado automaticamente
.\mvnw spring-boot:test-run     # sobe a app via TestPrediozenApplication (Postgres via Testcontainers)
.\mvnw test                     # todos os testes
.\mvnw test -Dtest=PrediozenApplicationTests#contextLoads   # um único teste
.\mvnw package                  # build do jar
```

## Arquitetura

Spring Boot 4.2.0 / Java 25 / Maven, pacote base `com.prediozen`, banco PostgreSQL. Hoje é só o esqueleto do Spring Initializr (apenas `PrediozenApplication`); ainda não há controllers, entidades ou migrations.

- **Monólito modular** (ADR em `docs/adr/0001-monolito-modular.md`): módulos por domínio em `com.prediozen.{identidade,reservas,avisos,chamados,regimento}` mais `shared` (`identidade` é criado no M1). Tabelas e colunas da v1 em `docs/modelo-de-dados.md`. Um módulo não acessa repositórios/entidades/tabelas de outro; `shared` não depende de módulos de negócio. Novas decisões de arquitetura viram ADRs em `docs/adr/`, com trade-offs.
- **Perfis**: `dev` é o padrão (`application-dev.properties`); `prod` (`application-prod.properties`) desliga o Docker Compose e lê `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` do ambiente.
- **Banco sem datasource explícito em dev/testes**: a conexão vem por auto-configuração:
  - **Dev**: `spring-boot-docker-compose` lê `prediozen/compose.yaml` (Postgres 17, exposto no host na porta fixa 5433 para o DBeaver). Credenciais vêm de `prediozen/.env` (ignorado pelo git; copie de `.env.example`) — sem ele o compose falha.
  - **Testes**: `TestcontainersConfiguration` declara um `PostgreSQLContainer` com `@ServiceConnection`; `TestPrediozenApplication` reutiliza isso para rodar a app em dev com Testcontainers.
- **Schema via Flyway** (`spring-boot-starter-flyway` + `flyway-database-postgresql`): as migrations devem ir em `src/main/resources/db/migration` (pasta criada, ainda sem migrations). JPA/Hibernate é a camada de persistência (`spring-boot-starter-data-jpa`).
- **Boot 4 usa starters modulares**: web é `spring-boot-starter-webmvc` e cada starter tem seu par de teste (`spring-boot-starter-*-test`); ao adicionar uma capacidade, adicione também o starter de teste correspondente.
