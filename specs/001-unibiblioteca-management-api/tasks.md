---
description: "Task list for Plataforma UniBiblioteca API organized in 6 mandatory phases"
---

# Tasks: Plataforma UniBiblioteca — Gestão de Biblioteca Universitária

**Input**: Design documents from `/specs/001-unibiblioteca-management-api/`
**Prerequisites**: [plan.md](./plan.md), [spec.md](./spec.md), [research.md](./research.md), [data-model.md](./data-model.md), [contracts/rest-api.md](./contracts/rest-api.md)

> **Regra Constitucional (Princípio V)**: Implementar **apenas** a fase solicitada a cada comando, executar as verificações de compilação/teste da fase e **parar imediatamente** ao concluir.

---

## Fase 1: Domínio e Repositories

**Objetivo**: Estruturar o projeto Maven Wrapper (Java 21, Spring Boot 4.1.2), configurar os arquivos `.properties` (incluindo banco H2 em memória no `application-dev.properties`), implementar as entidades `Usuario`, `Obra`, `Exemplar`, `Emprestimo`, `Reserva` e `Multa` com seus respectivos Spring Data Repositories e validar a persistência/releitura com teste automatizado.

- [X] T001 Configurar estrutura raiz, `.gitignore`, `.dockerignore`, Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`) e `pom.xml`
- [X] T002 Configurar `src/main/java/br/edu/uea/unibiblioteca/UnibibliotecaApiApplication.java` e arquivos `.properties` (`src/main/resources/application.properties`, `src/main/resources/application-dev.properties` com H2 em memória, `src/main/resources/application-prod.properties` e `src/test/resources/application-test.properties`)
- [X] T003 [P] Criar enumerações de domínio (`TipoUsuario`, `StatusConta`, `StatusExemplar`, `StatusEmprestimo`, `StatusReserva`, `StatusPagamento`) em `src/main/java/br/edu/uea/unibiblioteca/model/`
- [X] T004 [P] Implementar entidades JPA `Usuario` e `Obra` com Lombok seletivo em `src/main/java/br/edu/uea/unibiblioteca/model/`
- [X] T005 Implementar entidades JPA `Exemplar` e `Reserva` com relacionamentos em `src/main/java/br/edu/uea/unibiblioteca/model/`
- [X] T006 Implementar entidades JPA `Emprestimo` e `Multa` com relacionamentos em `src/main/java/br/edu/uea/unibiblioteca/model/`
- [X] T007 [P] Implementar Spring Data Repositories (`UsuarioRepository`, `ObraRepository`, `ExemplarRepository`, `EmprestimoRepository`, `ReservaRepository`, `MultaRepository`) com `JpaSpecificationExecutor` em `src/main/java/br/edu/uea/unibiblioteca/repository/`
- [X] T008 Criar teste automatizado que persista e releia uma `Obra` com `Exemplar` e `Emprestimo` associado em `src/test/java/br/edu/uea/unibiblioteca/repository/DominioPersistenciaTest.java`
- [X] T009 Compilar e executar os testes automatizados da Fase 1 (`.\mvnw.cmd test`) e parar

**Checkpoint Fase 1**: Entidades JPA, repositórios e banco H2 em memória validados com teste automatizado passando.

---

## Fase 2: Serviços

**Objetivo**: Implementar regras de negócio transacionais isoladas na camada `service` (cobrindo `H1` a `H10`), exceções de domínio (`400`/`404`/`409`), carga fictícia `dev`, rotina de atrasos (`H8`), parametrização (`H9`), sugestões docentes (`H5`) e relatórios PDF/CSV (`H10`).

- [X] T010 Criar exceções de domínio (`RecursoNaoEncontradoException`, `RegraNegocioException`, `ParametroInvalidoException`) em `src/main/java/br/edu/uea/unibiblioteca/exception/` e entidades auxiliares de persistência caso necessárias para `H5`/`H9`
- [X] T011 [P] [US3] Implementar `UsuarioService` e `ObraService` / `ExemplarService` em `src/main/java/br/edu/uea/unibiblioteca/service/`
- [X] T012 [US3] Implementar `ReservaService` (validação de `0` exemplares disponíveis, ausência de multas e fila sequencial — `H1`) em `src/main/java/br/edu/uea/unibiblioteca/service/ReservaService.java`
- [X] T013 [US1] Implementar `EmprestimoService` e `MultaService` (empréstimo no balcão `H6`, prazo/limite professor `H4`, renovação online `H2`, devolução, cálculo de multa e baixa `H7`, histórico `H3`) em `src/main/java/br/edu/uea/unibiblioteca/service/`
- [X] T014 [P] [US8] Implementar serviços de sugestão de aquisição (`H5`), parametrização global (`H9`), rotina agendada de notificação `> 24h` (`H8`) e relatórios PDF/CSV (`H10`) em `src/main/java/br/edu/uea/unibiblioteca/service/`
- [X] T015 Criar carga inicial de dados fictícios (`@Profile("dev")`) e suíte de testes da camada `service` em `src/test/java/br/edu/uea/unibiblioteca/service/`
- [X] T016 Compilar e executar os testes automatizados da Fase 2 (`.\mvnw.cmd test`) e parar

**Checkpoint Fase 2**: Todas as regras de negócio `H1`–`H10` testadas e isoladas em `service`.

---

## Fase 3: DTOs, Controllers e Filtros

**Objetivo**: Implementar DTOs em Java `record`, mapeamentos diretos, filtros dinâmicos com `Specification`, paginação no banco (`size=20`), controllers REST e tratamento global de erros `400`/`404`/`409`.

- [X] T017 [P] Criar DTOs em Java `record` (requisições, respostas, `PaginaResponseDTO<T>` e `ErroRespostaDTO`) com Bean Validation em `src/main/java/br/edu/uea/unibiblioteca/dto/`
- [X] T018 [P] Implementar `Specification`s de filtros dinâmicos (`ObraSpecification`, `EmprestimoSpecification`, `ReservaSpecification`, `MultaSpecification`, `UsuarioSpecification`) em `src/main/java/br/edu/uea/unibiblioteca/repository/`
- [X] T019 Implementar handler global `@RestControllerAdvice` para erros `400`, `404` e `409` em `src/main/java/br/edu/uea/unibiblioteca/controller/GlobalExceptionHandler.java`
- [X] T020 [P] Implementar controllers de catálogo e circulação (`ObraController`, `ExemplarController`, `ReservaController`, `EmprestimoController`, `MultaController`) com paginação `size=20` em `src/main/java/br/edu/uea/unibiblioteca/controller/`
- [X] T021 [P] Implementar controllers de usuários, sugestões, parâmetros e relatórios (`UsuarioController`, `SugestaoAquisicaoController`, `ParametroController`, `RelatorioController`) em `src/main/java/br/edu/uea/unibiblioteca/controller/`
- [X] T022 Criar testes automatizados de controllers, filtros `Specification`, paginação e respostas `400`/`404`/`409` em `src/test/java/br/edu/uea/unibiblioteca/controller/`
- [X] T023 Compilar e executar os testes automatizados da Fase 3 (`.\mvnw.cmd test`) e parar

**Checkpoint Fase 3**: Endpoints REST operacionais com DTOs `record`, filtros dinâmicos, paginação `size=20` e tratamento `400`/`404`/`409`.

---

## Fase 4: Segurança

**Objetivo**: Configurar Spring Security stateless + OAuth2 Resource Server / Nimbus JOSE (JWT), login e RBAC estrito para `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO` e `ROLE_ADMIN`.

- [X] T024 Implementar `SecurityConfig`, `BCryptPasswordEncoder`, `JwtEncoder`/`JwtDecoder` JOSE e conversão de autoridades `ROLE_*` (`JwtRolesConverter`) em `src/main/java/br/edu/uea/unibiblioteca/security/`
- [X] T025 Implementar `AuthController` (`POST /api/auth/token`, `/api/auth/login` e `GET /api/auth/me`) e aplicar regras RBAC por perfil em todos os endpoints REST
- [X] T026 Criar testes automatizados de autenticação JWT (`401`), seeder `dev` e autorização RBAC (`200`/`201` vs. `403`) para os 4 perfis em `src/test/java/br/edu/uea/unibiblioteca/security/`
- [X] T027 Compilar e executar os testes automatizados da Fase 4 (`.\mvnw.cmd test`) e parar

**Checkpoint Fase 4**: Autenticação OAuth2 Resource Server / JWT e controle de acesso por perfil validados.

---

## Fase 5: Swagger e Insomnia

**Objetivo**: Configurar documentação interativa OpenAPI (`springdoc 3.2.0`) com suporte Bearer JWT e disponibilizar coleção completa do Insomnia para `H1` a `H10`.

- [X] T028 Configurar `OpenApiConfig` e metadados OpenAPI 3.1 / `springdoc 3.2.0` com esquema Bearer JWT e suporte ao Swagger UI habilitado no perfil `dev`
- [X] T029 Gerar coleção completa e organizada do Insomnia com ambientes e requisições dos 4 perfis (`H1`–`H10`) em `docs/insomnia-collection.json`
- [X] T030 Validar geração de `/v3/api-docs`, `/swagger-ui.html` e integridade do JSON da coleção Insomnia, executar `.\mvnw.cmd test` e parar

**Checkpoint Fase 5**: Documentação Swagger UI e coleção Insomnia prontas para demonstração didática.

---

## Fase 6: Docker Compose

**Objetivo**: Preparar empacotamento e orquestração de produção com PostgreSQL, migrações Flyway e `ddl-auto=validate`.

- [X] T031 Criar migrações SQL de produção `V1__criar_tabelas_unibiblioteca.sql` e `V2__dados_iniciais.sql` em `src/main/resources/db/migration/` compatíveis com PostgreSQL 16 e `spring.jpa.hibernate.ddl-auto=validate`
- [X] T032 Configurar `server.port=8081` em `application.properties` e criar `Dockerfile` multi-stage (Eclipse Temurin Java 21), `compose.yaml` (`db` PostgreSQL 16 + `api` porta `8081:8081`) e `.env.example`
- [X] T033 Validar build/JAR, migrações Flyway com `ddl-auto=validate`, configuração do Docker Compose e testes finais e parar

**Checkpoint Fase 6**: Plataforma pronta para implantação reproduzível via Docker Compose.
