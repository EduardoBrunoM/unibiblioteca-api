# Implementation Plan: Plataforma UniBiblioteca — Gestão de Biblioteca Universitária

**Branch**: `001-unibiblioteca-management-api` | **Date**: 2026-12-06 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-unibiblioteca-management-api/spec.md`

## Summary

Construir a API RESTful didática em camadas da **Plataforma UniBiblioteca** (`br.edu.uea.unibiblioteca`) sobre **Java 21**, **Maven Wrapper** e **Spring Boot `4.1.2`**, cobrindo os quatro perfis institucionais (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN`), as histórias de usuário `H1` a `H10` e o Modelo de Domínio (`Usuario`, `Obra`, `Exemplar`, `Emprestimo`, `Reserva`, `Multa`, além das entidades auxiliares de persistência `SugestaoAquisicao` e `ParametroCirculacao`). A arquitetura adota injeção exclusiva por construtor, DTOs imutáveis em Java `record` com mapeamentos diretos, Lombok seletivo nas entidades, regras de negócio transacionais isoladas nos serviços, filtros dinâmicos via `Specification` com paginação no banco (`size=20`), tratamento padronizado de erros (`400`, `404`, `409`), autenticação stateless OAuth2 Resource Server / JOSE (JWT), documentação `springdoc-openapi-starter-webmvc-ui` `3.2.0` + coleção Insomnia, configuração do Spring 100% em arquivos `.properties` (`dev` com H2/dados fictícios e `prod` com PostgreSQL/Flyway/`ddl-auto=validate`) e orquestração em Docker Compose, organizada estritamente em **6 fases sequenciais**.

## Technical Context

**Language/Version**: Java 21 LTS (build via Maven Wrapper `./mvnw` / `.\mvnw.cmd`)

**Primary Dependencies**:
- Spring Boot `4.1.2` (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-security`, `spring-boot-starter-oauth2-resource-server` / Nimbus JOSE, `spring-boot-starter-flyway`, `spring-boot-h2console`, `spring-boot-starter-mail`)
- Flyway PostgreSQL (`org.flywaydb:flyway-database-postgresql`)
- OpenAPI / Swagger UI (`org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.0`)
- Lombok (`org.projectlombok:lombok` — uso seletivo em entidades, sem `@Data`)
- Relatórios PDF/CSV (`com.github.librepdf:openpdf` para PDF + gerador CSV UTF-8 nativo)

**Storage**:
- Perfil `dev` / `test`: H2 Database em memória (`ddl-auto=create-drop`, Flyway desabilitado, carga automática de dados fictícios em `dev`)
- Perfil `prod`: PostgreSQL (via Docker Compose) com migrações Flyway (`src/main/resources/db/migration/`) e `spring.jpa.hibernate.ddl-auto=validate`

**Testing**: JUnit 5 + Mockito + starters de teste do Spring Boot 4 (`spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`, `spring-boot-starter-security-test`) sobre H2 isolado (`application-test.properties`)

**Target Platform**: Servidor JVM Linux/Windows (containerizado em produção com Docker + Docker Compose)

**Project Type**: `web-service` (API RESTful didática em camadas)

**Performance Goals**: Consultas paginadas (`size` padrão `20`) com filtros `Specification` respondendo em `< 2s` (p95) e exportação de relatórios PDF/CSV em `< 10s` para até 50.000 registros

**Constraints**:
- Configuração do Spring **exclusivamente** em arquivos `.properties` (`application.properties`, `application-dev.properties`, `application-prod.properties`, `application-test.properties`); zero arquivos `.yml`/`.yaml` do Spring
- Pacote raiz `br.edu.uea.unibiblioteca` dividido estritamente nas camadas `model`, `repository`, `service`, `dto`, `controller` e `security` (com subpacote técnico mínimo `exception` para `@RestControllerAdvice` 400/404/409)
- Injeção exclusiva por construtor (`private final`), DTOs em `record`, mapeamentos diretos sem MapStruct/ModelMapper e controllers sem acesso direto a repositories
- Implementação dividida exatamente nas **6 fases solicitadas**, executando apenas uma fase por comando, rodando verificações e parando ao concluir

**Scale/Scope**: 4 perfis RBAC, 10 histórias de usuário (`H1`–`H10`), 6 entidades centrais do diagrama + 2 entidades auxiliares (`SugestaoAquisicao` e `ParametroCirculacao`), ~24 endpoints REST documentados no Swagger e no Insomnia

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### Avaliação Pré-Fase 0 e Pós-Fase 1 (Aprovada ✅)

- [x] **I. Arquitetura Didática em Camadas**: Estrutura em `br.edu.uea.unibiblioteca.{model,repository,service,dto,controller,security}`; controllers delegam exclusivamente aos services e jamais acessam repositories diretamente.
- [x] **II. Injeção por Construtor, DTOs em `record` e Lombok Seletivo**: Dependências gerenciadas declaradas como `private final` via construtor; todos os payloads e respostas HTTP modelados como Java `record` em `dto` com mapeamento direto; Lombok limitado a `@Getter`/`@Setter`/`@NoArgsConstructor` nas entidades JPA (sem `@Data` e sem Lombok em `record`).
- [x] **III. Regras de Negócio Isoladas nos Serviços**: Cálculos de prazo/multa, limites simultâneos por perfil, fila de reservas, limite de renovações, agendamento de notificações (`H8`) e relatórios (`H10`) isolados em `service` com `@Transactional`.
- [x] **IV. Spring em `.properties` e Docker Compose em Produção**: Configurações exclusivamente em `application.properties`, `application-dev.properties`, `application-prod.properties` e `application-test.properties`; ambiente `prod` orquestrado via `docker-compose.yml` com PostgreSQL + Flyway + `ddl-auto=validate`.
- [x] **V. Execução Estrita por Fase**: Plano particionado exatamente nas 6 fases solicitadas, com portão de verificação e parada obrigatória ao final de cada fase. Nenhum código de aplicação foi implementado durante `/speckit-plan`.

## Project Structure

### Documentation (this feature)

```text
specs/001-unibiblioteca-management-api/
├── plan.md              # Este plano de implementação (/speckit-plan)
├── research.md          # Decisões arquiteturais e de stack (Phase 0)
├── data-model.md        # Entidades JPA, enums, relacionamentos e transições (Phase 1)
├── quickstart.md        # Guia de execução e validação dev/prod (Phase 1)
├── contracts/
│   └── rest-api.md      # Contratos de endpoints, DTOs, paginação, RBAC e erros 400/404/409
└── tasks.md             # Lista de tarefas acionáveis (/speckit-tasks — próximo passo)
```

### Source Code (repository root)

```text
docker-compose.yml
Dockerfile
.env.example
pom.xml
mvnw
mvnw.cmd
docs/
└── insomnia-collection.json
src/
├── main/
│   ├── java/br/edu/uea/unibiblioteca/
│   │   ├── UnibibliotecaApiApplication.java
│   │   ├── model/                 # Entidades JPA (Usuario, Obra, Exemplar, Emprestimo, Reserva, Multa, SugestaoAquisicao, ParametroCirculacao) + Enums
│   │   ├── repository/            # Interfaces JpaRepository + JpaSpecificationExecutor + Specifications dinâmicas + DataSeeder dev
│   │   ├── service/               # Regras de negócio transacionais, validações 400/404/409, agendamento H8 e relatórios PDF/CSV H10
│   │   ├── dto/                   # Contratos imutáveis em Java record (requisições, respostas, paginação e erro padrão)
│   │   ├── controller/            # Endpoints REST paginados (size=20) + @RestControllerAdvice global (400/404/409)
│   │   ├── security/              # SecurityFilterChain, OAuth2 Resource Server / Nimbus JOSE JWT, UserDetails e RBAC
│   │   └── exception/             # Exceções técnicas enxutas de domínio (400/404/409) traduzidas na camada HTTP
│   └── resources/
│       ├── application.properties
│       ├── application-dev.properties
│       ├── application-prod.properties
│       └── db/
│           └── migration/
│               └── V1__init_schema.sql
└── test/
    ├── java/br/edu/uea/unibiblioteca/
    │   ├── repository/
    │   ├── service/
    │   ├── controller/
    │   └── security/
    └── resources/
        └── application-test.properties
```

**Structure Decision**: Projeto único Maven (`br.edu.uea.unibiblioteca`) seguindo fielmente as seis camadas didáticas da Constituição (`model`, `repository`, `service`, `dto`, `controller`, `security`) e o pacote auxiliar enxuto `exception` (explicitamente previsto na Constituição para exceções de negócio/tratamento global HTTP `400`/`404`/`409`), mantendo 100% da configuração Spring em arquivos `.properties`.

---

## Roadmap das 6 Fases de Implementação

> **Regra Constitucional de Execução**: No `/speckit-tasks` e no `/speckit-implement`, o trabalho será organizado e executado **exatamente nestas 6 fases**, implementando apenas a fase solicitada a cada comando, executando as verificações correspondentes e parando ao concluir.

### Fase 1 — Domínio e Repositories
- **Escopo**: Inicialização do projeto Maven Wrapper (`pom.xml` com Java 21 e Spring Boot `4.1.2`), arquivos `.properties` (`application.properties`, `application-dev.properties`, `application-prod.properties`, `application-test.properties`), migração Flyway `V1__init_schema.sql` alinhada ao PostgreSQL (`ddl-auto=validate`), enums e entidades JPA em `model` (`Usuario`, `Obra`, `Exemplar`, `Emprestimo`, `Reserva`, `Multa`, `SugestaoAquisicao`, `ParametroCirculacao` com Lombok seletivo), repositórios Spring Data JPA (`JpaRepository` + `JpaSpecificationExecutor`) em `repository` e carga inicial de dados fictícios para o perfil `dev`.
- **Verificação de Parada**: Compilação limpa (`.\mvnw.cmd test-compile` / `test`) validando subida do contexto JPA em H2, integridade das entidades/relacionamentos e carga fictícia `dev`.

### Fase 2 — Serviços
- **Escopo**: Exceções de domínio (`400`/`404`/`409`) e serviços transacionais (`@Transactional`) em `service` com injeção exclusiva por construtor cobrindo integralmente as regras de `H1` a `H10`: catálogo/exemplares, fila de reservas (`0` disponíveis + sem multas), empréstimo no balcão (`H6`), prazos e limites docentes (`H4`: 30 dias / 5 obras), renovação online (`H2`: +7 dias, máx. 3x, sem reserva concorrente), histórico e débitos (`H3`), devolução com cálculo automático de multa e baixa (`H7`), sugestões de aquisição (`H5`), rotina diária e acionamento de notificações `> 24h` (`H8`), parametrização global (`H9`) e geração de relatórios em PDF e CSV (`H10`).
- **Verificação de Parada**: Suíte de testes unitários/integração da camada `service` aprovada cobrindo regras felizes e bloqueios de negócio.

### Fase 3 — DTOs, Controllers e Filtros
- **Escopo**: DTOs imutáveis em Java `record` com Bean Validation em `dto` (incluindo `PaginaResponseDTO<T>` e `ErroRespostaDTO`), `Specification`s de filtros dinâmicos no banco (`ObraSpecification`, `EmprestimoSpecification`, etc.), paginação no banco com `size` padrão `20`, mapeamentos diretos entidade ↔ DTO, controllers REST em `controller` (sem acesso direto a `repository`) e handler global `@RestControllerAdvice` traduzindo erros `400`, `404` e `409`.
- **Verificação de Parada**: Testes de camada web/integração validando rotas, paginação `size=20`, filtros dinâmicos `Specification` e contratos JSON `400`/`404`/`409`.

### Fase 4 — Segurança
- **Escopo**: Implementação completa de `br.edu.uea.unibiblioteca.security` com Spring Security stateless + OAuth2 Resource Server / Nimbus JOSE (`JwtEncoder`, `JwtDecoder`, `BCryptPasswordEncoder`), endpoint `/api/auth/login` e `/api/auth/me`, extração de claims `ROLE_*` e autorização por perfil (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN`) em todos os endpoints conforme a matriz RBAC de [rest-api.md](./contracts/rest-api.md).
- **Verificação de Parada**: Testes automatizados de autenticação JWT (`401`) e autorização RBAC por perfil (`200`/`201` vs. `403`) aprovados.

### Fase 5 — Swagger e Insomnia
- **Escopo**: Configuração e enriquecimento didático do `springdoc-openapi-starter-webmvc-ui` `3.2.0` (`OpenAPI` bean com esquema Bearer JWT, tags por domínio, descrições de códigos `200`/`201`/`400`/`401`/`403`/`404`/`409`) e criação da coleção completa do **Insomnia** (`docs/insomnia-collection.json`) com variáveis de ambiente, logins dos 4 perfis e requisições prontas para demonstrar `H1` a `H10`.
- **Verificação de Parada**: Validação de geração de `/v3/api-docs` e `/swagger-ui.html` em execução/teste e validação sintática do arquivo `docs/insomnia-collection.json`.

### Fase 6 — Docker Compose
- **Escopo**: Criação de `Dockerfile` multi-stage otimizado para Java 21 + Maven Wrapper, `docker-compose.yml` para produção orquestrando `postgres` (com volume persistente e `healthcheck`) e `unibiblioteca-api` com `SPRING_PROFILES_ACTIVE=prod`, Flyway ativo e `spring.jpa.hibernate.ddl-auto=validate`, além de `.env.example` e documentação operacional.
- **Verificação de Parada**: Validação do build da imagem/configuração do Compose (`docker compose config` / subida dos containers quando Docker disponível) e execução final completa da suíte de testes.

---

## Complexity Tracking

> **Nenhuma violação constitucional identificada.** Os itens abaixo registram apenas decisões explícitas permitidas pela Constituição para transparência arquitetural:

| Item Arquitetural | Por que Necessário | Alternativa Descartada |
|-------------------|--------------------|------------------------|
| Pacote auxiliar `exception` | Isolar `RecursoNaoEncontradoException` (`404`), `RegraNegocioException` (`409`) e `ParametroInvalidoException` (`400`) consumidas por `service` e traduzidas na borda HTTP, conforme previsto na seção *Restrições Arquiteturais* da Constituição. | Usar exceções genéricas (`RuntimeException` / `IllegalArgumentException`) misturando semânticas HTTP `400`, `404` e `409`. |
| Entidades auxiliares `SugestaoAquisicao` e `ParametroCirculacao` | Persistir de forma durável em H2/PostgreSQL as histórias obrigatórias `H5` (sugestão docente `PENDENTE`) e `H9` (taxas e prazos globais) ao lado das 6 entidades do diagrama. | Manter estado volátil em memória, o que perderia configurações e sugestões ao reiniciar containers em produção. |
