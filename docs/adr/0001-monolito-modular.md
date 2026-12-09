# ADR 0001 — Monólito modular em vez de microsserviços

- **Status:** Aceita
- **Data:** 2026-12-09

## Contexto

O PredioZen é uma plataforma de gestão de condomínio com quatro capacidades iniciais: reservas de áreas comuns, avisos, chamados de manutenção e assistente de IA sobre o regimento interno. O projeto é desenvolvido por uma pessoa, evolui em entregas pequenas e deve, no futuro, alimentar um app mobile (Android/iOS) via API.

Precisamos decidir como organizar o back-end: um único deployable com fronteiras internas claras, ou vários serviços independentes desde o início.

## Decisão

Adotamos um **monólito modular**: uma única aplicação Spring Boot (`com.prediozen`) e um único banco PostgreSQL, organizada em **módulos por domínio** (pacotes de topo):

| Módulo      | Responsabilidade                                   |
|-------------|----------------------------------------------------|
| `reservas`  | Áreas comuns, disponibilidade, conflito de horários |
| `avisos`    | Comunicados aos moradores                          |
| `chamados`  | Chamados de manutenção e seu histórico             |
| `regimento` | Assistente de IA (RAG) sobre o regimento interno   |
| `shared`    | Apenas o que é realmente transversal (ex.: tratamento de erros) |

Regras de fronteira:

1. Um módulo **não acessa** repositórios, entidades ou tabelas de outro módulo. A comunicação é feita por uma API pública do módulo (serviço/interface) ou por eventos de domínio.
2. Cada módulo é dono das suas tabelas. Nada de `JOIN` entre tabelas de módulos diferentes; se for necessário, referencie por ID.
3. Código em `shared` não depende de nenhum módulo de negócio.
4. As regras serão verificadas automaticamente (ArchUnit ou Spring Modulith) assim que houver código suficiente para isso ser útil.

## Alternativas consideradas

### Microsserviços desde o início
- **Prós:** deploy e escala independentes por serviço; isolamento de falhas; liberdade de stack por serviço.
- **Contras:** custo operacional alto (múltiplos pipelines, service discovery, observabilidade distribuída, consistência eventual); transações distribuídas; muito mais infraestrutura para uma única pessoa manter. Os limites de domínio ainda não são conhecidos, então traçá-los cedo tende a errar e é caro de corrigir.

### Monólito em camadas tradicional (`controller/service/repository` globais)
- **Prós:** é o que a maioria dos tutoriais mostra; zero cerimônia.
- **Contras:** o acoplamento entre domínios cresce sem barreiras e o código vira um "big ball of mud"; extrair um serviço no futuro exige desembaraçar tudo.

## Consequências

**Positivas**
- Um deploy, um banco, transações ACID locais: simples de rodar, testar e depurar.
- Os módulos já nascem com fronteiras, então extrair um deles para um serviço é viável depois, se houver motivo real (carga, equipe, ciclo de release).
- Menor custo de infraestrutura e de cloud nesta fase.

**Negativas / riscos**
- Disciplina é necessária: sem verificação automática, as fronteiras erodem. Mitigação: regra 4 acima.
- Escala e falha acoplam toda a aplicação. Aceitável para o porte atual.
- O módulo `regimento` (IA/RAG) pode ter perfil de carga e dependências bem diferentes; é o candidato mais provável a ser extraído primeiro.

## Quando revisitar

- Um módulo precisar escalar de forma muito diferente dos demais.
- Mais de uma equipe passar a trabalhar no projeto com ciclos de release distintos.
- O módulo `regimento` exigir runtime próprio (ex.: Python, GPU).
