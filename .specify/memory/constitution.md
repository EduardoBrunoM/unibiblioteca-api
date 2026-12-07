<!--
Sync Impact Report
- Version change: 1.0.0 → 1.1.0
- Modified principles:
  - I. Arquitetura Didática em Camadas (NON-NEGOTIABLE) → I. Arquitetura Didática em Camadas (NON-NEGOTIABLE) (reforço explícito: controllers não acessam repositories diretamente)
  - II. Injeção de Dependências Exclusivamente por Construtor + III. Contratos de API com DTOs em `record` → consolidados e expandidos em II. Injeção por Construtor, DTOs em `record` e Lombok Seletivo
  - IV. Isolamento de Validações e Regras de Negócio na Camada `service` → III. Isolamento de Regras de Negócio nos Serviços
  - V. Configuração Exclusiva via Arquivos `.properties` → IV. Configuração Spring Exclusiva em `.properties` e Docker Compose em Produção (exigindo application.properties, application-dev.properties, application-prod.properties e Docker Compose)
- Added principles/sections:
  - V. Execução Incremental por Fase com Verificação e Parada Obrigatória (NON-NEGOTIABLE)
- Removed sections: None
- Templates requiring updates:
  - ✅ updated: .specify/templates/plan-template.md (Constitution Check, perfis .properties, Docker Compose e regra de parada por fase)
  - ✅ updated: .specify/templates/tasks-template.md (convenções de arquivos .properties/Docker Compose, Lombok seletivo e execução estrita por fase)
  - ✅ verified (no changes needed): .specify/templates/spec-template.md
  - ✅ verified (no changes needed): .specify/templates/checklist-template.md
  - ⚠ N/A (not present yet): README.md, docker-compose.yml
- Follow-up TODOs: None
-->

# UniBiblioteca API Constitution

## Core Principles

### I. Arquitetura Didática em Camadas (NON-NEGOTIABLE)

O sistema UniBiblioteca DEVE ser estruturado como uma API didática organizada estritamente em seis
camadas explícitas: `model`, `repository`, `service`, `dto`, `controller` e `security`.

- O fluxo de dependência DEVE ser unidirecional: `controller` → `service` → `repository` → `model`,
  com `dto` trafegando nas fronteiras da API e `security` atuando transversalmente na autenticação e
  autorização.
- Controllers NÃO DEVEM injetar nem acessar `repository` diretamente em nenhuma hipótese.
- `repository` DEVE restringir-se exclusivamente às operações de persistência e consulta de entidades
  `model`.
- O código DEVE privilegiar clareza didática, nomes autodescritivos e soluções diretas sobre
  abstrações excessivas.

**Justificativa**: A divisão clássica e rigorosa em seis camadas facilita o ensino, a leitura do
fluxo ponta a ponta e a manutenção desacoplada de cada responsabilidade.

### II. Injeção por Construtor, DTOs em `record` e Lombok Seletivo

Os componentes da aplicação DEVEM combinar segurança estrutural, imutabilidade nos contratos HTTP e
redução criteriosa de código repetitivo:

- **Injeção por Construtor**: Todas as dependências entre beans gerenciados (`controller`,
  `service`, `security` e componentes auxiliares) DEVEM ser declaradas como `private final` e
  injetadas exclusivamente por construtor. Injeção por campo (`@Autowired` em atributo) e injeção
  por setter NÃO DEVEM ser utilizadas.
- **DTOs em `record`**: Todos os contratos de entrada e saída da API na camada `dto` DEVEM ser
  implementados como Java `record`. Entidades `model` NÃO DEVEM ser expostas nem recebidas
  diretamente nos endpoints REST.
- **Lombok Seletivo**: O uso de Lombok DEVE ser pontual e intencional (ex.: `@Getter`, `@Setter`,
  `@NoArgsConstructor` em entidades `model`, ou `@RequiredArgsConstructor` onde não comprometa a
  clareza didática). Anotações amplas e perigosas em entidades JPA como `@Data`, `@ToString`
  irrestrito em relacionamentos ou `@EqualsAndHashCode` automático em coleções lazy NÃO DEVEM ser
  utilizadas; DTOs `record` NÃO DEVEM usar Lombok.

**Justificativa**: Construtor explícito/imutável previne estado inválido e facilita testes; `record`
garante contratos concisos e imutáveis; e o uso seletivo de Lombok evita armadilhas clássicas de
JPA/proxies sem poluir o código.

### III. Isolamento de Regras de Negócio nos Serviços

Todas as regras de negócio, validações de domínio e orquestrações transacionais DEVEM residir
exclusivamente na camada `service`.

- Controllers DEVEM atuar apenas como adaptadores HTTP (receber DTOs, acionar validações sintáticas
  de entrada como Bean Validation, delegar ao `service` e devolver o DTO e o status HTTP adequado).
- Controllers NÃO DEVEM acessar `repository` diretamente nem implementar cálculos, decisões de
  domínio ou controle transacional.
- Validações semânticas (unicidade, disponibilidade de exemplares, limites de empréstimo, bloqueios,
  prazos e transições de estado) DEVEM ser verificadas na camada `service`, lançando exceções de
  negócio claras tratadas de forma padronizada.

**Justificativa**: Concentrar toda a inteligência do domínio em `service` garante uma única fonte de
verdade, evita duplicação entre endpoints e viabiliza testes unitários rápidos e isolados.

### IV. Configuração Spring Exclusiva em `.properties` e Docker Compose em Produção

A configuração do Spring Boot DEVE ser realizada exclusivamente por meio de arquivos `.properties`,
e o ambiente de produção DEVE ser orquestrado com Docker Compose.

- O projeto DEVE manter e utilizar os arquivos `application.properties` (configuração comum e
  seleção de perfil padrão), `application-dev.properties` (desenvolvimento local) e
  `application-prod.properties` (produção), além de `application-test.properties` quando necessário
  para testes automatizados.
- Arquivos YAML (`application.yml`, `application-*.yml` ou `*.yaml`) para configuração do Spring NÃO
  DEVEM ser criados nem utilizados.
- A execução e infraestrutura de produção (aplicação e serviços dependentes, como banco de dados)
  DEVEM ser definidas via **Docker Compose** na raiz do projeto, fornecendo credenciais e parâmetros
  sensíveis por variáveis de ambiente consumidas pelo `application-prod.properties`.

**Justificativa**: Padronizar a configuração do Spring em `.properties` evita mistura de formatos e
erros de indentação em sala de aula, enquanto o Docker Compose garante reprodutibilidade e paridade
na implantação de produção.

### V. Execução Incremental por Fase com Verificação e Parada Obrigatória (NON-NEGOTIABLE)

A implementação do sistema DEVE avançar estritamente uma fase por vez, conforme solicitado em cada
comando do usuário.

- Cada execução DEVE implementar **apenas** o escopo da fase explicitamente solicitada no comando
  atual, sendo proibido antecipar tarefas, classes ou configurações pertencentes a fases seguintes.
- Ao término da fase solicitada, o agente/desenvolvedor DEVE executar as verificações aplicáveis
  (compilação, testes da fase e checagem de conformidade com esta Constituição) e corrigir eventuais
  falhas daquela fase antes de encerrar.
- Concluídas e aprovadas as verificações da fase atual, a execução DEVE **parar imediatamente**,
  apresentando um resumo objetivo do que foi entregue e verificado, aguardando nova instrução para
  prosseguir.

**Justificativa**: A progressão controlada fase a fase assegura acompanhamento didático, revisão
incremental de qualidade e impede desvios acumulativos entre etapas do projeto.

## Restrições Arquiteturais e Estrutura do Projeto

O repositório da UniBiblioteca API DEVE seguir a organização canônica abaixo:

```text
unibiblioteca-api/
├── docker-compose.yml                         # Orquestração do ambiente de produção
├── Dockerfile                                 # Imagem de produção da API (quando aplicável à fase)
└── src/
    ├── main/
    │   ├── java/<pacote-base>/
    │   │   ├── model/                         # Entidades JPA/domínio e enums (Lombok seletivo)
    │   │   ├── repository/                    # Interfaces Spring Data / acesso a dados
    │   │   ├── service/                       # Regras de negócio, validações e transações
    │   │   ├── dto/                           # Contratos da API em Java record
    │   │   ├── controller/                    # Endpoints REST (sem acesso direto a repository)
    │   │   └── security/                      # Autenticação, autorização, filtros e políticas
    │   └── resources/
    │       ├── application.properties         # Propriedades base do Spring
    │       ├── application-dev.properties     # Perfil de desenvolvimento
    │       └── application-prod.properties    # Perfil de produção (integrado ao Docker Compose)
    └── test/
        ├── java/<pacote-base>/                # Testes unitários e de integração por camada
        └── resources/
            └── application-test.properties    # Perfil de testes (quando aplicável)
```

- Pacotes utilitários estritamente técnicos (como tratamento global de exceções) SÓ PODEM ser
  adicionados se mantiverem escopo enxuto e respeitarem integralmente as seis camadas principais.
- Segredos de produção NÃO DEVEM ser gravados em texto puro em `application-prod.properties`,
  devendo usar placeholders de variáveis de ambiente (`${VAR_NAME}`).

## Fluxo de Desenvolvimento e Portões de Qualidade

Em todo planejamento (`/speckit-plan`), geração de tarefas (`/speckit-tasks`), implementação
(`/speckit-implement`) e revisão de código, DEVEM ser validados os seis portões obrigatórios:

1. **Camadas e Fronteiras**: Apenas `model`, `repository`, `service`, `dto`, `controller` e
   `security` para o domínio/API; nenhum `controller` acessa `repository` diretamente.
2. **Injeção por Construtor**: Todas as dependências gerenciadas são `private final` via construtor.
3. **DTOs `record` e Lombok Seletivo**: Contratos HTTP exclusivamente em `record`; Lombok restrito
   ao uso seguro e sem `@Data` em entidades JPA.
4. **Serviços como Núcleo de Negócio**: Regras de negócio e validações semânticas isoladas em
   `service`.
5. **Spring em `.properties` + Docker Compose**: Configuração do Spring apenas em
   `application.properties`, `application-dev.properties` e `application-prod.properties` (zero YAML
   do Spring) e produção empacotada via Docker Compose.
6. **Disciplina de Fase**: Somente a fase pedida no comando foi implementada, todas as verificações
   da fase passaram e a execução parou ao concluir.

Qualquer necessidade extraordinária de exceção DEVE ser justificada previamente na tabela
*Complexity Tracking* do `plan.md` e aprovada pelo usuário antes da codificação.

## Governance

Esta Constituição é a norma arquitetural e operacional máxima do projeto UniBiblioteca API,
prevalecendo sobre convenções informais ou preferências individuais.

- **Procedimento de Emenda**: Alterações nesta Constituição EXIGEM documentação clara da mudança,
  atualização sincronizada dos templates em `.specify/templates/`, revisão do *Sync Impact Report* e
  atualização da data em *Last Amended*.
- **Política de Versionamento (SemVer)**:
  - `MAJOR`: Remoção ou alteração incompatível de princípios ou restrições obrigatórias.
  - `MINOR`: Inclusão de novo princípio/seção ou expansão material das regras arquiteturais e de
    execução.
  - `PATCH`: Ajustes redacionais, correções ortográficas ou esclarecimentos sem impacto normativo.
- **Verificação Contínua**: Especificações, planos, listas de tarefas e entregas de cada fase DEVEM
  comprovar aderência explícita a todos os princípios antes do encerramento da etapa.

**Version**: 1.1.0 | **Ratified**: 2026-12-06 | **Last Amended**: 2026-12-06
