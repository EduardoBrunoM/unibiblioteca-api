# Implementation Plan: [FEATURE]

**Branch**: `[###-feature-name]` | **Date**: [DATE] | **Spec**: [link]

**Input**: Feature specification from `/specs/[###-feature-name]/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command; its definition describes the execution workflow.

## Summary

[Extract from feature spec: primary requirement + technical approach from research]

## Technical Context

<!--
  ACTION REQUIRED: Replace the content in this section with the technical details
  for the project. The structure here is presented in advisory capacity to guide
  the iteration process.
-->

**Language/Version**: [e.g., Python 3.11, Swift 5.9, Rust 1.75 or NEEDS CLARIFICATION]

**Primary Dependencies**: [e.g., FastAPI, UIKit, LLVM or NEEDS CLARIFICATION]

**Storage**: [if applicable, e.g., PostgreSQL, CoreData, files or N/A]

**Testing**: [e.g., pytest, XCTest, cargo test or NEEDS CLARIFICATION]

**Target Platform**: [e.g., Linux server, iOS 15+, WASM or NEEDS CLARIFICATION]

**Project Type**: [e.g., library/cli/web-service/mobile-app/compiler/desktop-app or NEEDS CLARIFICATION]

**Performance Goals**: [domain-specific, e.g., 1000 req/s, 10k lines/sec, 60 fps or NEEDS CLARIFICATION]

**Constraints**: [domain-specific, e.g., <200ms p95, <100MB memory, offline-capable or NEEDS CLARIFICATION]

**Scale/Scope**: [domain-specific, e.g., 10k users, 1M LOC, 50 screens or NEEDS CLARIFICATION]

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- [ ] **I. Arquitetura Didática em Camadas**: Estrutura respeita estritamente `model`, `repository`, `service`, `dto`, `controller` e `security`; controllers NÃO acessam `repository` diretamente.
- [ ] **II. Injeção por Construtor, DTOs em `record` e Lombok Seletivo**: Dependências gerenciadas `private final` via construtor; DTOs da API como Java `record`; Lombok apenas seletivo (sem `@Data` em entidades JPA e sem Lombok em `record`).
- [ ] **III. Regras de Negócio Isoladas nos Serviços**: Regras de negócio, validações semânticas e transações concentradas exclusivamente em `service`.
- [ ] **IV. Spring em `.properties` e Docker Compose em Produção**: Configuração do Spring exclusivamente em `application.properties`, `application-dev.properties` e `application-prod.properties` (zero YAML do Spring); ambiente de produção via `docker-compose.yml`.
- [ ] **V. Execução Estrita por Fase**: O plano particiona entregas em fases independentes onde cada comando implementa apenas a fase solicitada, executa verificações e para ao concluir.

## Project Structure

### Documentation (this feature)

```text
specs/[###-feature]/
├── plan.md              # This file (/speckit-plan command output)
├── research.md          # Phase 0 output (/speckit-plan command)
├── data-model.md        # Phase 1 output (/speckit-plan command)
├── quickstart.md        # Phase 1 output (/speckit-plan command)
├── contracts/           # Phase 1 output (/speckit-plan command)
└── tasks.md             # Phase 2 output (/speckit-tasks command - NOT created by /speckit-plan)
```

### Source Code (repository root)
<!--
  ACTION REQUIRED: Replace the placeholder tree below with the concrete layout
  for this feature. Delete unused options and expand the chosen structure with
  real paths (e.g., apps/admin, packages/something). The delivered plan must
  not include Option labels.
-->

```text
# Estrutura padrão UniBiblioteca API (camadas didáticas + .properties + Docker Compose)
docker-compose.yml
Dockerfile
src/
├── main/
│   ├── java/<pacote-base>/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── service/
│   │   ├── dto/
│   │   ├── controller/
│   │   └── security/
│   └── resources/
│       ├── application.properties
│       ├── application-dev.properties
│       └── application-prod.properties
└── test/
    ├── java/<pacote-base>/
    │   ├── service/
    │   ├── controller/
    │   └── repository/
    └── resources/
        └── application-test.properties
```

**Structure Decision**: [Document the selected structure and reference the real
directories captured above]

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| [e.g., 4th project] | [current need] | [why 3 projects insufficient] |
| [e.g., Repository pattern] | [specific problem] | [why direct DB access insufficient] |
