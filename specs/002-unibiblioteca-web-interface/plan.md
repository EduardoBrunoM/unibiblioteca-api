# Implementation Plan: Interface Gráfica Web UniBiblioteca (Frontend Angular)

**Branch**: `002-unibiblioteca-web-interface` | **Date**: 2026-12-08 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/002-unibiblioteca-web-interface/spec.md` & Figma Prototype `WMRzFawOIKHkleeezuCe4d`

## Summary

Implementar a aplicação web SPA da **Plataforma UniBiblioteca** em **Angular (Standalone Components)** no diretório `/frontend` do monorepositório, reproduzindo a identidade visual e os componentes do protótipo no Figma (`WMRzFawOIKHkleeezuCe4d` — tipografia `Inter`, paleta azul institucional `#163b65` / `#142d49` / `#f4f7fb` / `#dce6f0`, capas editoriais e indicadores KPI) e integrando-se à API Spring Boot (`http://localhost:8081/api`) via proxy de desenvolvimento (`/api/**` → `http://localhost:8081`) e reverse proxy Nginx em produção. A arquitetura contempla `AuthService` reativo com Signals, `jwtInterceptor` anexando o token Bearer, `httpErrorInterceptor` padronizando os erros `400`/`401`/`403`/`404`/`409`, `Route Guards` funcionais e bloqueio visual por perfil (`ROLE_ADMIN`, `ROLE_FUNCIONARIO`, `ROLE_PROFESSOR`, `ROLE_ALUNO`), organizada estritamente nas **6 fases solicitadas**.

## Technical Context

**Language/Version**: TypeScript 5.x + HTML5 + CSS3 sobre **Node.js 22 LTS** (`v22.12.0` / npm `10.9.2`)

**Primary Dependencies**:
- Angular `19+` (Standalone Components, Signals, `@angular/router`, `@angular/common/http` com `withInterceptors`, `@angular/forms` `ReactiveFormsModule`)
- Servidor estático e proxy reverso de produção: **Nginx** (`nginx:1.27-alpine`)

**Storage**: `localStorage` do navegador apenas para persistência local da sessão JWT (`unibiblioteca.auth`); todos os dados de domínio persistem na API Spring Boot (`/backend`: H2 em `dev`, PostgreSQL 16 em `prod`)

**Testing**: Testes unitários/componentes do Angular (`ng test` / build de verificação `ng build --configuration production`) + validação integrada com os 17 testes do backend e Docker Compose

**Target Platform**: Navegadores modernos desktop e mobile responsivo; empacotado em container Nginx orquestrado no `compose.yaml` junto a `db` (PostgreSQL 16) e `api` (Spring Boot `4.1.2`)

**Project Type**: `web-application` (Monorepositório: `/backend` Spring Boot + `/frontend` Angular Standalone + `compose.yaml`)

**Performance Goals**: Carregamento inicial enxuto com *lazy-loading* por rota (`loadComponent`), feedback visual imediato (`loading` states) e paginação de 20 itens sincronizada com o banco

**Constraints**:
- Sem repositório `.git` próprio dentro de `/frontend` (`--skip-git`); versionamento único na raiz do monorepositório
- Proxy local `frontend/proxy.conf.json` redirecionando `/api/**` para `http://localhost:8081`
- Preservação integral de todas as regras constitucionais do `/backend` (zero arquivos YAML no Spring, DTOs `record`, camadas isoladas)
- Execução estrita em **6 fases**, implementando apenas a fase solicitada a cada comando, executando verificações e parando ao concluir

**Scale/Scope**: 4 perfis RBAC, ~10 componentes de página standalone + 7 componentes visuais compartilhados inspirados no Design System do Figma (`2:21`), integração com todos os endpoints REST de `/api/**` e orquestração Docker de 3 containers

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### Avaliação Pré-Fase 0 e Pós-Fase 1 (Aprovada ✅)

- [x] **I. Arquitetura Didática em Camadas**: O `/backend` permanece 100% intacto nas seis camadas (`model`, `repository`, `service`, `dto`, `controller`, `security`); o `/frontend` adota separação didática equivalente (`core/models`, `core/services`, `core/interceptors`, `core/guards`, `shared/`, `features/`).
- [x] **II. Contratos Tipados (`record` DTOs ↔ Interfaces TS)**: O frontend consome exclusivamente os contratos imutáveis `record` expostos pela API Spring Boot, espelhados em interfaces TypeScript estritas sem acoplar entidades JPA.
- [x] **III. Isolamento das Regras de Negócio**: Os cálculos definitivos de multas, prazos (14/30 dias), fila de reservas e limites permanecem na camada `service` do backend; o frontend aplica validações preventivas de formulário e bloqueios visuais de UX coerentes com essas regras.
- [x] **IV. Spring em `.properties` e Docker Compose em Produção**: Nenhuma configuração YAML foi adicionada ao Spring Boot; o `compose.yaml` na raiz evoluirá na Fase 5 para orquestrar os **3 serviços de produção** (`db` PostgreSQL 16, `api` Spring Boot e `frontend` Nginx).
- [x] **V. Execução Estrita por Fase (NON-NEGOTIABLE)**: O trabalho está organizado exatamente nas **6 fases solicitadas**, com verificação e parada obrigatória ao final de cada fase. Nenhum código em `/frontend` foi implementado nesta etapa de planejamento.

---

## Inspeção do Protótipo Figma e Mapeamento de Componentes

Inspeção realizada diretamente no arquivo Figma `WMRzFawOIKHkleeezuCe4d` (`Page 1` / `0:1`):

1. **Tokens Visuais Base (`2:21 UniBiblioteca · Componentes locais`)**:
   - Fonte: `'Inter', sans-serif` (`400`, `500`, `600`, `700`).
   - Cores: `#163b65` (azul institucional primário), `#142d49` (títulos), `#2878b5` / `#236596` (destaques), `#f4f7fb` (fundo geral), `#ffffff` (cartões), `#dce6f0` (bordas `1px`), `#526981` (texto secundário), `#fff0df`/`#875014` (alerta de indisponibilidade/atraso).
2. **Mapeamento das Telas Principais (Standalone Components)**:
   - **`LoginComponent`** ← Frame `2:2` (`01 · Login`): Painel institucional esquerdo `#163b65` com marca, ilustração editorial e apresentação + formulário direito de `416px` (`Matrícula ou e-mail`, `Senha` com toggle de visibilidade e botão `Entrar`).
   - **`AppShellComponent` + `SidebarComponent` + `TopbarComponent`** ← Frames `2:7` e `2:9`: Navegação lateral de `248px` com itens filtrados pelo perfil logado e barra superior de `76px` com breadcrumb, notificações e chip da conta autenticada + botão sair.
   - **`DashboardComponent`** ← Frame `2:6` (`02 · Dashboard do aluno`): Banner de boas-vindas personalizado (`"Olá, <Nome>!"`), 3 cartões KPI (`Empréstimos ativos`, `Livros atrasados`, `Reservas`), tabela `"Próximas devoluções"` com pílulas `No prazo` / `Em atraso` e vitrine `"Livros em destaque"` (adaptando indicadores operacionais para `FUNCIONARIO`/`ADMIN`).
   - **`CatalogoObrasComponent` & `ObraDetalheComponent`** ← Frames `2:11` (`03 · Catálogo de livros`) e `2:16` (`04 · Detalhes do livro`): Busca textual + seletores de filtro (`categoria`, `autor`, `isbn`), grade responsiva de 4 colunas com capas editoriais (`Livro / Disponível` vs. `Livro / Indisponível`), paginação `size=20` e ficha completa com card `Disponibilidade / Reserva` (`2:6180`).
   - **`MinhaContaComponent` (+ `SugestaoAquisicaoComponent`)** ← Navegação acadêmica (`Meus Empréstimos`, `Minhas Reservas`, `Histórico`, `Multas`): Empréstimos ativos com renovação online (`+7 dias`, bloqueada visualmente em `3/3` renovações, atraso ou multa pendente), fila de reservas com cancelamento, histórico de devoluções, extrato de multas/débitos e formulário docente de sugestão de livros (`ROLE_PROFESSOR`).
   - **`BalcaoEmprestimosComponent` (+ Módulos `Admin*Component`)** ← Extensão operacional/administrativa do Design System `2:21`: Retirada física no balcão (`matriculaUsuario` + `codigoEtiqueta`), devolução física exibindo multa calculada na hora, baixa de quitação de multas (`ROLE_FUNCIONARIO`), gestão mestre de obras/exemplares, gestão de usuários, parametrização global e exportação PDF/CSV (`ROLE_ADMIN`).

*(Mapeamento completo de DTOs e rotas REST detalhado em [data-model.md](./data-model.md) e [contracts/api-integration.md](./contracts/api-integration.md)).*

---

## Project Structure

### Documentation (this feature)

```text
specs/002-unibiblioteca-web-interface/
├── plan.md              # Este plano de implementação (/speckit-plan)
├── research.md          # Inspeção Figma, tokens visuais e decisões Angular (Phase 0)
├── data-model.md        # Interfaces TypeScript DTO e mapeamento Figma → Componentes (Phase 1)
├── quickstart.md        # Guia de execução local (proxy :4200 → :8081) e Docker 3 serviços (Phase 1)
├── contracts/
│   └── api-integration.md  # Mapeamento completo Angular Services ↔ Spring Boot REST + Erros HTTP
└── tasks.md             # Lista de tarefas acionáveis (/speckit-tasks — próximo passo)
```

### Source Code (monorepo root)

```text
unibiblioteca-api/
├── backend/                                   # API Spring Boot 4.1.2 (Java 21, porta 8081 — já implementada)
├── compose.yaml                               # Orquestrador Docker (evoluído na Fase 5 para db + api + frontend)
├── docs/
└── frontend/                                  # Aplicação Angular Standalone (a ser criada a partir da Fase 1)
    ├── Dockerfile                             # Multi-stage Node 22 build → Nginx Alpine (Fase 5)
    ├── nginx.conf                             # SPA fallback (try_files) + reverse proxy /api/ → http://api:8081/api/
    ├── proxy.conf.json                        # Proxy dev /api → http://localhost:8081 (Fase 1)
    ├── angular.json
    ├── package.json
    ├── tsconfig.json
    └── src/
        ├── index.html                         # Fonte Inter + título institucional UniBiblioteca
        ├── styles.css                         # Design tokens CSS extraídos do Figma (cores, tipografia, cards, inputs)
        └── app/
            ├── app.component.ts
            ├── app.config.ts                  # provideRouter, provideHttpClient(withInterceptors([jwtInterceptor, httpErrorInterceptor]))
            ├── app.routes.ts                  # Rotas lazy-loaded protegidas por authGuard e roleGuard
            ├── core/
            │   ├── models/                    # Interfaces TypeScript espelhando todos os record DTOs da API
            │   ├── services/                  # AuthService, AcervoService, CirculacaoService, ContaAdminService, NotificationService
            │   ├── interceptors/              # jwt.interceptor.ts, http-error.interceptor.ts
            │   └── guards/                    # auth.guard.ts, role.guard.ts
            ├── shared/
            │   ├── layout/                    # AppShellComponent, SidebarComponent, TopbarComponent
            │   ├── components/                # EditorialCoverComponent, StatusPillComponent, KpiCardComponent, PaginationComponent, FeedbackToastComponent
            │   └── directives/                # HasRoleDirective (*appHasRole)
            └── features/
                ├── auth/login/                # LoginComponent (Figma 01 · Login)
                ├── dashboard/                 # DashboardComponent (Figma 02 · Dashboard)
                ├── acervo/
                │   ├── catalogo-obras/        # CatalogoObrasComponent (Figma 03 · Catálogo)
                │   └── obra-detalhe/          # ObraDetalheComponent (Figma 04 · Detalhes + Reserva)
                ├── minha-conta/               # MinhaContaComponent (Empréstimos +7d, Reservas, Histórico, Multas)
                ├── docente/                   # SugestaoAquisicaoComponent (ROLE_PROFESSOR)
                ├── balcao/                    # BalcaoEmprestimosComponent (ROLE_FUNCIONARIO: Empréstimo, Devolução, Baixa)
                └── admin/                     # GestaoAcervoComponent, GestaoUsuariosComponent, ParametrosRelatoriosComponent
```

**Structure Decision**: Estrutura monorepo com `/frontend` Angular 100% standalone sem `.git` interno, comunicando-se via caminho relativo `/api` redirecionado por `proxy.conf.json` em desenvolvimento (`:4200` → `:8081`) e por `nginx.conf` em produção (`frontend` → `api:8081`).

---

## Roadmap das 6 Fases de Implementação

> **Regra Constitucional de Execução**: Cada comando de implementação executará **exclusivamente** a fase solicitada, rodará as verificações de build/teste cabíveis e **parará imediatamente** ao concluir.

### Fase 1 — Estrutura do Monorepositório e Login JWT
- **Escopo**: Inicializar o projeto Angular standalone em `/frontend` (sem Git próprio), configurar `proxy.conf.json` (`/api` → `http://localhost:8081`), aplicar os design tokens globais extraídos do Figma (`Inter`, `#163b65`, `#f4f7fb`, `#dce6f0`), criar modelos base de autenticação, `AuthService` (JWT + `localStorage` + Signals), `jwtInterceptor`, `authGuard`/`roleGuard`, tela `LoginComponent` fiel ao frame `01 · Login` (`2:2`) e shell base autenticado (`AppShellComponent`, `SidebarComponent`, `TopbarComponent`).
- **Verificação de Parada**: `npm run build` sem erros e testes validando fluxo de login JWT, injeção do header `Bearer` e proteção de rotas.

### Fase 2 — Módulo de Obras e Acervo (Consulta/Filtros)
- **Escopo**: Implementar `AcervoService`, componentes compartilhados de capa editorial (`EditorialCoverComponent`), pílulas de disponibilidade e paginação (`size=20`), tela `CatalogoObrasComponent` fiel ao frame `03 · Catálogo de livros` (`2:11`) com filtros dinâmicos (`titulo`, `autor`, `categoria`, `isbn`), tela `ObraDetalheComponent` fiel ao frame `04 · Detalhes do livro` (`2:16`) e `DashboardComponent` (`02 · Dashboard` `2:6`) conectado aos dados reais.
- **Verificação de Parada**: `npm run build` e testes validando listagem paginada, filtros combinados e exibição de disponibilidade por obra.

### Fase 3 — Módulo de Empréstimos, Reservas e Multas
- **Escopo**: Implementar `CirculacaoService` e `ContaAdminService` (operações de leitor/docente/balcão): solicitação e cancelamento de reserva para obras sem estoque (`0` disponíveis), painel **`MinhaContaComponent`** (empréstimos ativos com renovação online `+7 dias`, fila de reservas, histórico e débitos/multas), `SugestaoAquisicaoComponent` (`ROLE_PROFESSOR`) e **`BalcaoEmprestimosComponent`** (`ROLE_FUNCIONARIO`: empréstimo físico por matrícula/etiqueta, devolução física com exibição de multa apurada e baixa de quitação de multas).
- **Verificação de Parada**: `npm run build` e testes cobrindo reserva sem estoque, renovação online, empréstimo/devolução no balcão e baixa de multa.

### Fase 4 — Controle Visual de Permissões e Tratamento de Erros
- **Escopo**: Implementar `HasRoleDirective` (`*appHasRole`), bloqueios visuais preventivos em botões/ações não permitidas ou inelegíveis (reserva com estoque `> 0`, renovação `>= 3` ou vencida, menus por perfil), módulos administrativos de `ROLE_ADMIN` (`GestaoAcervoComponent`, `GestaoUsuariosComponent`, `ParametrosRelatoriosComponent` com download PDF/CSV), `httpErrorInterceptor` + `FeedbackToastComponent` tratando padronizadamente `400` (com `camposInvalidos`), `401`, `403`, `404` e `409`, além de estados consistentes de *loading* e *empty state* em todos os formulários e tabelas.
- **Verificação de Parada**: `npm run build` e testes validando bloqueio visual por role/regra e tradução amigável dos erros `400`/`401`/`403`/`404`/`409`.

### Fase 5 — Dockerfile (Nginx) e Atualização do `compose.yaml` para 3 Serviços
- **Escopo**: Criar `frontend/nginx.conf` (SPA routing `try_files $uri $uri/ /index.html` + proxy reverso `/api/` → `http://api:8081/api/`), `frontend/Dockerfile` multi-stage (`node:22-alpine` build → `nginx:1.27-alpine` runtime) + `frontend/.dockerignore`, e atualizar o `compose.yaml` na raiz do monorepositório para orquestrar os **3 serviços** (`db` PostgreSQL 16, `api` Spring Boot `:8081` e `frontend` Nginx `:4200:80`).
- **Verificação de Parada**: Validação sintática com `docker compose config --quiet` e build limpo do frontend e backend.

### Fase 6 — Validação Final Integrada
- **Escopo**: Validação integrada fim a fim entre `/frontend`, `/backend` e banco de dados (`db`), execução completa das suítes de testes automatizados de frontend e backend, conferência de conformidade dos 4 perfis (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN`) e atualização final da documentação operacional em `/docs` / `quickstart.md`.
- **Verificação de Parada**: Todos os testes de backend e frontend aprovados, build de produção validado e `compose.yaml` dos 3 serviços verificado.

---

## Complexity Tracking

> **Nenhuma violação constitucional identificada.** Registro de alinhamento monorepo:

| Item Arquitetural | Por que Necessário | Alternativa Descartada |
|-------------------|--------------------|------------------------|
| Diretório `/frontend` Angular Standalone no mesmo repositório Git | Entregar a interface gráfica integrada ao `/backend` com orquestração única dos 3 containers no `compose.yaml`, mantendo `/backend` 100% aderente às regras Java/Spring/`.properties` da Constituição. | Repositório separado sem orquestração unificada no `compose.yaml`, dificultando a execução e avaliação integrada do sistema completo. |
