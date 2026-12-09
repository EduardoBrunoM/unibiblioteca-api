# Tasks: Interface Gráfica Web UniBiblioteca (Frontend Angular)

**Feature**: `002-unibiblioteca-web-interface`
**Input**: Documentos de design em `/specs/002-unibiblioteca-web-interface/` (`plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/api-integration.md`, `quickstart.md`) e Histórias de Domínio `H1` a `H10` (`/specs/001-unibiblioteca-management-api/spec.md`)
**Protótipo Figma**: `WMRzFawOIKHkleeezuCe4d` (`01 · Login`, `02 · Dashboard do aluno`, `03 · Catálogo de livros`, `04 · Detalhes do livro`, `UniBiblioteca · Componentes locais`)
**Diretório Alvo do Frontend**: `/frontend` (Angular Standalone Components, sem `.git` interno, integrado via proxy a `http://localhost:8081/api`)

---

## Formato Obrigatório do Checklist: `- [ ] [ID] [P?] [US?] Descrição com caminho e vínculo (Perfis | H1–H10)`

- **`[P]`**: Tarefa paralelizável (atua em arquivo independente, sem bloqueio por tarefa incompleta da mesma etapa).
- **`[US1..US6]`**: Rótulo da História de Interface em `specs/002-unibiblioteca-web-interface/spec.md`.
- **`(Perfis: ROLE_* | Histórias: H1–H10)`**: Vínculo explícito de cada tarefa aos perfis RBAC (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN`) e às Histórias de Usuário do domínio (`H1` a `H10`).

---

## Matriz de Rastreabilidade: Histórias (`H1`–`H10` & `US1`–`US6`) × Perfis × Fases

| História de Domínio (`H1`–`H10`) | História de Interface (`spec.md`) | Perfis Vinculados | Fases de Entrega no `/frontend` |
|----------------------------------|-----------------------------------|-------------------|---------------------------------|
| **Transversal (Autenticação JWT e RBAC)** | **US1** — Acesso Autenticado e Navegação por Perfil (`P1`) | `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | **Fase 1**, **Fase 4**, **Fase 5**, **Fase 6** |
| **H1** — Pesquisar e Reservar Livro | **US2** — Consulta Paginada ao Acervo e Reserva sem Estoque (`P1`) | `ROLE_ALUNO`, `ROLE_PROFESSOR` | **Fase 2** (catálogo/filtros/detalhes), **Fase 3** (reserva `0` disp.), **Fase 4** (bloqueio visual), **Fase 6** |
| **H2** — Renovar Empréstimo Online (`+7d`, máx. `3`) | **US4** — Painel "Minha Conta", Renovação Online e Débitos (`P2`) | `ROLE_ALUNO`, `ROLE_PROFESSOR` | **Fase 3** (renovação online), **Fase 4** (bloqueio `3/3`, atraso, `409`), **Fase 6** |
| **H3** — Consultar Histórico e Débitos | **US4** — Painel "Minha Conta", Renovação Online e Débitos (`P2`) | `ROLE_ALUNO`, `ROLE_PROFESSOR` | **Fase 2** (KPIs dashboard), **Fase 3** (histórico e extrato de multas), **Fase 6** |
| **H4** — Empréstimo com Prazo Expandido Docente (`30d` / `5` obras) | **US3** & **US5** — Balcão Presencial e Área Docente (`P1`/`P2`) | `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO` | **Fase 3** (comprovante `30d` e limites docentes), **Fase 4** (conflito `409` na 6ª obra), **Fase 6** |
| **H5** — Sugerir Aquisição de Livros | **US5** — Área Docente e Sugestão de Aquisição (`P2`) | `ROLE_PROFESSOR` (`ROLE_FUNCIONARIO`/`ROLE_ADMIN` leitura) | **Fase 3** (formulário e listagem `PENDENTE`), **Fase 4** (visibilidade RBAC), **Fase 6** |
| **H6** — Registrar Empréstimo no Balcão | **US3** — Módulo de Balcão Presencial (`P1`) | `ROLE_FUNCIONARIO` | **Fase 3** (retirada por matrícula/etiqueta), **Fase 4** (`404`/`409`), **Fase 6** |
| **H7** — Registrar Devolução e Baixa de Multa | **US3** — Módulo de Balcão Presencial (`P1`) | `ROLE_FUNCIONARIO` | **Fase 3** (devolução física com multa + quitação `PAGA`), **Fase 4** (bloqueio de multa já paga), **Fase 6** |
| **H8** — Notificar Empréstimos Atrasados (`> 24h`) | **US3** — Módulo de Balcão Presencial (`P1`) | `ROLE_FUNCIONARIO` | **Fase 3** (acionamento operacional de notificação de atrasos), **Fase 6** |
| **H9** — Configurar Parâmetros Globais | **US6** — Administração Mestre (`P3`) | `ROLE_ADMIN` (`ROLE_FUNCIONARIO` consulta) | **Fase 4** (tela de parametrização `GET/PUT /api/parametros`), **Fase 6** |
| **H10** — Gerar Relatórios de Circulação (`PDF`/`CSV`) | **US6** — Administração Mestre (`P3`) | `ROLE_ADMIN` | **Fase 4** (exportação `Blob` PDF/CSV filtrada por período/categoria), **Fase 6** |

---

## Fase 1: Estrutura do Monorepositório e Login JWT

**Objetivo**: Inicializar o projeto Angular standalone em `/frontend` (sem repositório `.git` interno), configurar o proxy de desenvolvimento `/api/**` → `http://localhost:8081`, aplicar os tokens visuais extraídos do protótipo Figma (`Inter`, `#163b65`, `#142d49`, `#f4f7fb`, `#dce6f0`) e entregar a autenticação JWT completa com `AuthService`, `jwtInterceptor`, `Route Guards`, tela `01 · Login` e layout base autenticado.

**Teste Independente da Fase 1**: Executar `npm run build` em `/frontend` sem erros, autenticar-se em `/login` contra `POST /api/auth/token`, confirmar anexação do header `Authorization: Bearer <token>`, exibição da navegação adaptada por perfil e bloqueio de rotas protegidas para visitantes não autenticados.

- [X] T001 Inicializar aplicação Angular standalone sem Git interno (`--skip-git --standalone --routing --style=css`) em `frontend/package.json`, `frontend/angular.json` e `frontend/tsconfig.json` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T002 [P] Configurar redirecionamento local `/api` para `http://localhost:8081` em `frontend/proxy.conf.json` e vincular `proxyConfig` no target `serve` em `frontend/angular.json` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T003 [P] Configurar fonte institucional `Inter`, metadados da aplicação e variáveis CSS globais do Design System Figma (`#163b65`, `#142d49`, `#2878b5`, `#f4f7fb`, `#dce6f0`, `#fff0df`) em `frontend/src/index.html` e `frontend/src/styles.css` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T004 [P] Criar tipos e interfaces base de autenticação, paginação e erro (`RoleUsuario`, `TipoUsuario`, `StatusConta`, `LoginRequest`, `TokenResponse`, `UsuarioResponse`, `PaginaResponse<T>`, `ErroResposta`) em `frontend/src/app/core/models/auth.models.ts` e `frontend/src/app/core/models/common.models.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T005 [US1] Implementar `AuthService` com Signals reativos de sessão, persistência em `localStorage` (`unibiblioteca.auth`), decodificação/expiração do JWT, `POST /api/auth/token`, `GET /api/auth/me` e `logout()` em `frontend/src/app/core/services/auth.service.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T006 [P] [US1] Implementar interceptor funcional `jwtInterceptor` anexando `Authorization: Bearer <token>` nas chamadas `/api/**` (exceto login público) em `frontend/src/app/core/interceptors/jwt.interceptor.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T007 [P] [US1] Implementar guardas funcionais `authGuard`, `guestGuard` e `roleGuard` (baseado em `ROLE_ADMIN`, `ROLE_FUNCIONARIO`, `ROLE_PROFESSOR`, `ROLE_ALUNO`) em `frontend/src/app/core/guards/auth.guard.ts` e `frontend/src/app/core/guards/role.guard.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T008 [US1] Implementar tela `LoginComponent` fiel ao frame Figma `01 · Login` (`2:2` — painel institucional `#163b65` com marca/ilustração editorial + formulário reativo `Matrícula ou e-mail`, `Senha` com toggle de visibilidade, estado de carregamento e alerta de falha `401`) em `frontend/src/app/features/auth/login/login.component.ts`, `.html` e `.css` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T009 [US1] Implementar layout autenticado (`AppShellComponent`, `SidebarComponent` de `248px` filtrada por perfil e `TopbarComponent` de `76px` com chip do usuário e botão Sair) fiel aos símbolos Figma `2:7` e `2:9` em `frontend/src/app/shared/layout/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T010 [US1] Configurar provedores globais (`provideRouter`, `provideHttpClient(withInterceptors([jwtInterceptor]))`) e árvore inicial de rotas lazy-loaded (`/login`, `/inicio` e shell protegido) em `frontend/src/app/app.config.ts`, `frontend/src/app/app.routes.ts` e `frontend/src/app/app.component.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T011 Executar verificação objetiva de compilação/build de produção do Angular (`cd frontend && npm run build -- --configuration production`) e confirmar ausência de diretório `frontend/.git` ao encerrar a Fase 1 em `frontend/dist/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)

> **Checkpoint & Verificação Objetiva da Fase 1 (Parada Obrigatória)**:
> - Comando: `Set-Location frontend; npm run build -- --configuration production`
> - Critério de aprovação: Compilação TypeScript/Angular com `exit code 0`, geração limpa dos bundles em `frontend/dist/`, rota `/login` e `AuthService` + `jwtInterceptor` + `Guards` operacionais. **Parar imediatamente após o relato.**

---

## Fase 2: Módulo de Obras e Acervo (Consulta/Filtros)

**Objetivo**: Implementar a experiência completa de descoberta do acervo bibliográfico e painel inicial conforme os frames Figma `02 · Dashboard do aluno` (`2:6`), `03 · Catálogo de livros` (`2:11`) e `04 · Detalhes do livro` (`2:16`), com paginação de 20 itens e filtros dinâmicos combináveis por título, autor, ISBN e categoria.

**Teste Independente da Fase 2**: Executar `npm run build` em `/frontend` sem erros, navegar por `/inicio`, `/catalogo` e `/catalogo/:idObra`, filtrar obras por título, autor, ISBN e categoria, alternar páginas e validar a exibição correta dos selos `Disponível` / `Indisponível` e quantitativos de exemplares.

- [X] T012 [P] [US2] Criar interfaces TypeScript do domínio de acervo (`ObraRequest`, `ObraResponse`, `ExemplarRequest`, `ExemplarResponse`, `StatusExemplar`, `FiltroObrasParams`) em `frontend/src/app/core/models/acervo.models.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`)
- [X] T013 [US2] Implementar `AcervoService` integrando `GET /api/obras` (paginado `size=20` com filtros `titulo`, `autor`, `isbn`, `categoria`), `GET /api/obras/{idObra}`, `POST/PUT /api/obras` e `GET/POST /api/exemplares` em `frontend/src/app/core/services/acervo.service.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`)
- [X] T014 [P] [US2] Criar componentes visuais compartilhados de capa editorial (`EditorialCoverComponent`), pílula semântica (`StatusPillComponent`), cartão KPI (`KpiCardComponent`) e paginação (`PaginationComponent`) baseados em `2:21 UniBiblioteca · Componentes locais` em `frontend/src/app/shared/components/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`, `H3`)
- [X] T015 [US2] Implementar tela `CatalogoObrasComponent` fiel ao frame Figma `03 · Catálogo de livros` (`2:11`) com barra de busca, seletores de filtro (`titulo`, `autor`, `categoria`, `isbn`), contador de resultados, estados de *loading* / *empty state* e grade responsiva de cartões `Disponível` / `Indisponível` em `frontend/src/app/features/acervo/catalogo-obras/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`)
- [X] T016 [US2] Implementar tela `ObraDetalheComponent` fiel ao frame Figma `04 · Detalhes do livro` (`2:16`) exibindo capa editorial `334x390`, metadados (`Editora`, `Categoria`, `ISBN`), listagem de exemplares por etiqueta/status e cartão `Disponibilidade / Reserva` em `frontend/src/app/features/acervo/obra-detalhe/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`)
- [X] T017 [US2] Implementar `DashboardComponent` fiel ao frame Figma `02 · Dashboard do aluno` (`2:6`) com banner de saudação (`"Olá, <Nome>!"`), 3 indicadores KPI, tabela `"Próximas devoluções"` e vitrine `"Livros em destaque"` consumindo o acervo real (e atalhos rápidos adaptados ao perfil logado) em `frontend/src/app/features/dashboard/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`, `H3`, `H6`)
- [X] T018 [US2] Registrar rotas autenticadas `/inicio`, `/catalogo` e `/catalogo/:idObra` e links ativos no menu lateral em `frontend/src/app/app.routes.ts` e `frontend/src/app/shared/layout/sidebar/sidebar.component.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`, `H3`)
- [X] T019 Executar verificação objetiva de compilação/build de produção do Angular (`cd frontend && npm run build -- --configuration production`) validando o Módulo de Obras e Acervo ao final da Fase 2 em `frontend/dist/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`, `H3`)

> **Checkpoint & Verificação Objetiva da Fase 2 (Parada Obrigatória)**:
> - Comando: `Set-Location frontend; npm run build -- --configuration production`
> - Critério de aprovação: Build de produção Angular concluído com `exit code 0`, rotas lazy-loaded `/inicio`, `/catalogo` e `/catalogo/:idObra` compiladas sem erros de template ou tipagem. **Parar imediatamente após o relato.**

---

## Fase 3: Módulo de Empréstimos, Reservas e Multas

**Objetivo**: Implementar todos os fluxos transacionais de circulação acadêmica e atendimento presencial: solicitação/cancelamento de reserva para obras sem estoque (`H1`), painel **"Minha Conta"** com renovação online `+7 dias` (`H2`), histórico e extrato de débitos (`H3`), visualização de prazo estendido docente de `30 dias` / `5 obras` (`H4`), sugestão docente de aquisição (`H5`) e **Módulo de Balcão Presencial** para empréstimos físicos (`H6`), devoluções com cálculo imediato de multa e baixa de quitação (`H7`) e notificação de atrasos (`H8`).

**Teste Independente da Fase 3**: Executar `npm run build` em `/frontend` sem erros, solicitar reserva em obra com `0` disponíveis (`ROLE_ALUNO`/`ROLE_PROFESSOR`), renovar empréstimo em `/minha-conta`, enviar sugestão docente em `/sugestoes` (`ROLE_PROFESSOR`) e operar empréstimo, devolução com multa, baixa de multa e notificação de atrasos em `/balcao` (`ROLE_FUNCIONARIO`).

- [X] T020 [P] [US3] Criar interfaces TypeScript de circulação, conta acadêmica e sugestão docente (`ReservaRequest`, `ReservaResponse`, `EmprestimoRequest`, `DevolucaoBalcaoRequest`, `EmprestimoResponse`, `MultaResponse`, `NotificacaoAtrasoResponse`, `HistoricoDebitosResponse`, `SugestaoAquisicaoRequest`, `SugestaoAquisicaoResponse`) em `frontend/src/app/core/models/circulacao.models.ts` e `frontend/src/app/core/models/conta.models.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H8`)
- [X] T021 [US3] Implementar `CirculacaoService` mapeando `/api/reservas` (`POST`, `GET`, `PATCH /{id}/cancelar`), `/api/emprestimos` (`GET`, `POST /balcao`, `PATCH /{id}/renovar`, `PATCH /{id}/devolver`, `POST /devolucao-balcao`, `POST /notificar-atrasos`) e `/api/multas` (`GET`, `PATCH /{id}/baixar`) em `frontend/src/app/core/services/circulacao.service.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`, `H2`, `H4`, `H6`, `H7`, `H8`)
- [X] T022 [P] [US4] Implementar `ContaAdminService` (operações acadêmicas e docentes iniciais) mapeando `GET /api/usuarios/{idUsuario}/historico-debitos` e `GET/POST /api/sugestoes-aquisicao` em `frontend/src/app/core/services/conta-admin.service.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H3`, `H4`, `H5`)
- [X] T023 [US2] Integrar ação transacional de **Solicitar Reserva** (somente quando `exemplaresDisponiveis === 0`) com retorno da `posicaoFila` e prevenção de duplo clique em `frontend/src/app/features/acervo/obra-detalhe/obra-detalhe.component.ts` e `.html` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR` | Histórias: `H1`)
- [X] T024 [US4] Implementar painel `MinhaContaComponent` exibindo empréstimos ativos (prazos `14d` aluno / `30d` professor e contador `qtdRenovacoes/3`), ação **Renovar (+7 dias)**, fila de reservas ativas com cancelamento, histórico de devoluções e extrato/totalizador de multas pendentes em `frontend/src/app/features/minha-conta/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR` | Histórias: `H1`, `H2`, `H3`, `H4`)
- [X] T025 [US5] Implementar tela `SugestaoAquisicaoComponent` com formulário reativo validado (`titulo`, `autor`, `editora`, `edicao`, `disciplina`) e tabela paginada de acompanhamento com status `PENDENTE` em `frontend/src/app/features/docente/sugestao-aquisicao/` (Perfis: `ROLE_PROFESSOR` | Histórias: `H4`, `H5`)
- [X] T026 [US3] Implementar módulo `BalcaoEmprestimosComponent` — abas de **Retirada Física** (`matriculaUsuario` + `codigoEtiqueta` com comprovante exibindo prazo de `14` ou `30` dias) e **Devolução Física** (por etiqueta ou listagem ativa destacando imediatamente multa gerada por atraso) em `frontend/src/app/features/balcao/` (Perfis: `ROLE_FUNCIONARIO`, `ROLE_PROFESSOR`, `ROLE_ALUNO` | Histórias: `H4`, `H6`, `H7`)
- [X] T027 [US3] Completar `BalcaoEmprestimosComponent` com a aba de **Gestão e Baixa de Multas** (filtro `PENDENTE`/`PAGA` e ação `Registrar Quitação`) e botão operacional **Notificar Empréstimos Atrasados (> 24h)** exibindo resumo de notificações processadas em `frontend/src/app/features/balcao/` (Perfis: `ROLE_FUNCIONARIO` | Histórias: `H7`, `H8`)
- [X] T028 [US3] Conectar `DashboardComponent` aos dados reais de `HistoricoDebitosResponse` e `listarReservas` para leitores (`ROLE_ALUNO`/`ROLE_PROFESSOR`) e indicadores operacionais de circulação para equipe (`ROLE_FUNCIONARIO`/`ROLE_ADMIN`), registrando as rotas `/minha-conta`, `/sugestoes` e `/balcao` em `frontend/src/app/features/dashboard/dashboard.component.ts` e `frontend/src/app/app.routes.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H8`)
- [X] T029 Executar verificação objetiva de compilação/build de produção do Angular (`cd frontend && npm run build -- --configuration production`) validando o Módulo de Empréstimos, Reservas e Multas ao final da Fase 3 em `frontend/dist/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H8`)

> **Checkpoint & Verificação Objetiva da Fase 3 (Parada Obrigatória)**:
> - Comando: `Set-Location frontend; npm run build -- --configuration production`
> - Critério de aprovação: Build de produção Angular concluído com `exit code 0`, todas as telas transacionais (`MinhaContaComponent`, `SugestaoAquisicaoComponent`, `BalcaoEmprestimosComponent` e reserva em `ObraDetalheComponent`) compiladas e tipadas sem erros. **Parar imediatamente após o relato.**

---

## Fase 4: Controle Visual de Permissões e Tratamento de Erros

**Objetivo**: Consolidar o controle visual preventivo baseado em perfis (`*appHasRole`) e estado de negócio (bloqueio visual de ações não permitidas antes do clique), entregar os módulos administrativos exclusivos de governança institucional (`ROLE_ADMIN`: Gestão Mestre de Acervo, Gestão de Usuários, Parametrização `H9` e Relatórios `PDF`/`CSV` `H10`) e padronizar o tratamento global de erros HTTP (`400`, `401`, `403`, `404`, `409`).

**Teste Independente da Fase 4**: Executar `npm run build` em `/frontend` sem erros, validar que elementos restritos desaparecem ou ficam desabilitados com legenda explicativa conforme o perfil/estado, testar os formulários administrativos de `ROLE_ADMIN` (incluindo parâmetros `H9` e download PDF/CSV `H10`) e confirmar mensagens claras em português para erros `400`, `401`, `403`, `404` e `409`.

- [X] T030 [P] Implementar serviço reativo de notificações `NotificationService` e componente global `FeedbackToastComponent` (banners/toasts acessíveis para sucesso, aviso e erros HTTP) em `frontend/src/app/core/services/notification.service.ts` e `frontend/src/app/shared/components/feedback-toast/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T031 Implementar interceptor funcional `httpErrorInterceptor` traduzindo padronizadamente `400` (incluindo lista `camposInvalidos`), `401` (limpeza segura de sessão expirada + redirect `/login`), `403` (acesso negado por perfil), `404` (matrícula/etiqueta/recurso não encontrado), `409` (conflito exato de regra de negócio) e falha de rede `0/5xx`, registrando-o em `frontend/src/app/core/interceptors/http-error.interceptor.ts` e `frontend/src/app/app.config.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T032 [P] [US1] Implementar diretiva estrutural `HasRoleDirective` (`*appHasRole="['ROLE_ADMIN', ...]"`) reagindo aos Signals do `AuthService` para ocultação declarativa de botões, abas e ações não permitidas ao perfil em `frontend/src/app/shared/directives/has-role.directive.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T033 [P] [US6] Criar interfaces administrativas (`UsuarioRequest`, `ParametroCirculacaoRequest`, `ParametroCirculacaoResponse`, `FiltroRelatorioCirculacao`) e expandir `ContaAdminService` com `GET/POST /api/usuarios`, `GET/PUT /api/parametros` e `GET /api/relatorios/circulacao` (`responseType: 'blob'`) em `frontend/src/app/core/models/admin.models.ts` e `frontend/src/app/core/services/conta-admin.service.ts` (Perfis: `ROLE_ADMIN`, `ROLE_FUNCIONARIO` | Histórias: `H9`, `H10`)
- [X] T034 [US6] Implementar tela `GestaoAcervoComponent` para cadastro/edição mestre de obras (`POST/PUT /api/obras`) e adição/consulta de exemplares físicos por código de etiqueta (`POST/GET /api/exemplares`) com validação reativa e tratamento de duplicidade `409` em `frontend/src/app/features/admin/gestao-acervo/` (Perfis: `ROLE_ADMIN`, `ROLE_FUNCIONARIO` | Histórias: `H1`, `H4`, `H6`)
- [X] T035 [US6] Implementar tela `GestaoUsuariosComponent` para listagem paginada/filtrada e cadastro de contas institucionais (`ALUNO`, `PROFESSOR`, `FUNCIONARIO`, `ADMIN` e `statusConta`) com validação de e-mail, matrícula e senha em `frontend/src/app/features/admin/gestao-usuarios/` (Perfis: `ROLE_ADMIN`, `ROLE_FUNCIONARIO` | Histórias: `H1`–`H7`)
- [X] T036 [US6] Implementar tela `ParametrosRelatoriosComponent` contemplando o formulário de **Parametrização Institucional** (`PUT /api/parametros`: taxa diária de multa, prazos e limites de aluno/professor com bloqueio de valores `<= 0`) e o gerador de **Relatórios de Circulação** (`GET /api/relatorios/circulacao` em `PDF` e `CSV` com validação `dataFim >= dataInicio`) em `frontend/src/app/features/admin/parametros-relatorios/` (Perfis: `ROLE_ADMIN` | Histórias: `H9`, `H10`)
- [X] T037 [US1] Aplicar bloqueios visuais preventivos e legendas explicativas em toda a interface (`*appHasRole`, `[disabled]` para reserva com `exemplaresDisponiveis > 0` ou inadimplência, renovação com `qtdRenovacoes >= 3` ou vencida, baixa de multa já `PAGA`, e proteção `roleGuard` nas rotas `/admin/acervo`, `/admin/usuarios`, `/admin/parametros`, `/balcao`, `/sugestoes`, `/minha-conta`) em `frontend/src/app/app.routes.ts`, `frontend/src/app/shared/layout/sidebar/` e `frontend/src/app/features/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T038 Executar verificação objetiva de compilação/build de produção do Angular (`cd frontend && npm run build -- --configuration production`) validando permissões visuais, telas administrativas e interceptadores de erro ao final da Fase 4 em `frontend/dist/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)

> **Checkpoint & Verificação Objetiva da Fase 4 (Parada Obrigatória)**:
> - Comando: `Set-Location frontend; npm run build -- --configuration production`
> - Critério de aprovação: Build de produção Angular concluído com `exit code 0`, todas as rotas protegidas por `roleGuard`, diretiva `*appHasRole` ativa, `httpErrorInterceptor` registrado e módulos de `ROLE_ADMIN` (`H9` e `H10`) compilados sem alertas bloqueantes. **Parar imediatamente após o relato.**

---

## Fase 5: Dockerfile (Nginx) e Atualização do `compose.yaml` para 3 Serviços

**Objetivo**: Empacotar a aplicação Angular em imagem de produção multi-stage servida por **Nginx** (com suporte a roteamento SPA HTML5 e proxy reverso `/api/` → `http://api:8081/api/`) e evoluir o `compose.yaml` na raiz do monorepositório para orquestrar os **3 contêineres** (`db` PostgreSQL 16, `api` Spring Boot `:8081` e `frontend` Nginx `:4200:80`).

**Teste Independente da Fase 5**: Executar `npm run build` em `/frontend`, validar `docker compose config --quiet` na raiz do monorepositório sem erros sintáticos e confirmar a definição correta das dependências e healthchecks entre `db`, `api` e `frontend`.

- [X] T039 [P] Criar configuração de produção do Nginx com fallback SPA (`try_files $uri $uri/ /index.html`), cache de assets estáticos e reverse proxy `/api/` encaminhando para `http://api:8081/api/` em `frontend/nginx.conf` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T040 [P] Criar `Dockerfile` multi-stage do frontend (`node:22-alpine` executando `npm ci` e `npm run build -- --configuration production` → `nginx:1.27-alpine` servindo os estáticos compilados) e arquivo de exclusão de contexto Docker em `frontend/Dockerfile` e `frontend/.dockerignore` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T041 Atualizar o orquestrador na raiz do monorepositório para contemplar os **3 serviços** (`db` PostgreSQL 16, `api` Spring Boot na porta `8081` e `frontend` Nginx mapeado em `4200:80` dependendo de `api` saudável) e documentar variáveis opcionais de porta em `compose.yaml` e `.env.example` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [X] T042 Executar verificação objetiva de compilação/build de produção do Angular (`cd frontend && npm run build -- --configuration production`), verificar alinhamento do caminho de saída `dist/` com o `COPY --from=build` em `frontend/Dockerfile` e validar `docker compose config --quiet` em `compose.yaml` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)

> **Checkpoint & Verificação Objetiva da Fase 5 (Parada Obrigatória)**:
> - Comandos:
>   1. `Set-Location frontend; npm run build -- --configuration production`
>   2. `docker compose config --quiet` (na raiz do monorepositório)
> - Critério de aprovação: Build Angular com `exit code 0`, caminho exato do artefato em `frontend/dist/.../browser` conferido contra `frontend/Dockerfile` e especificação `compose.yaml` dos 3 serviços validada sem erros. **Parar imediatamente após o relato.**

---

## Fase 6: Validação Final Integrada

**Objetivo**: Executar e comprovar a validação integrada entre `/frontend`, `/backend` e a orquestração de 3 contêineres, cobrindo testes unitários/componentes do Angular para guardas, interceptadores, permissões e regras visuais dos 4 perfis (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN`), regressão completa dos 17 testes do backend Spring Boot e atualização final da documentação operacional do monorepositório.

**Teste Independente da Fase 6**: Todos os testes automatizados de frontend (`npm test -- --watch=false`) e backend (`.\mvnw.cmd test`) aprovados com `0` falhas, build de produção Angular aprovado com `exit code 0` e checklist das histórias `H1` a `H10` validado ponta a ponta.

- [ ] T043 [P] Implementar testes automatizados do núcleo de segurança e tratamento de erros no Angular (`AuthService`, `jwtInterceptor`, `httpErrorInterceptor`, `authGuard` e `roleGuard` cobrindo `400`, `401`, `403`, `404`, `409`) em `frontend/src/app/core/services/auth.service.spec.ts` e `frontend/src/app/core/interceptors/http-error.interceptor.spec.ts` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [ ] T044 [P] Implementar testes automatizados de componentes e regras visuais por perfil (`CatalogoObrasComponent`/`ObraDetalheComponent` para bloqueio de reserva com estoque `> 0`, `MinhaContaComponent` para bloqueio de renovação `>= 3` e `BalcaoEmprestimosComponent` para baixa de multa `PENDENTE` → `PAGA`) em `frontend/src/app/features/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H8`)
- [ ] T045 Executar validação cruzada dos contratos REST e regressão completa da API Spring Boot (`cd backend && .\mvnw.cmd test`) garantindo 100% de compatibilidade CORS/DTO/JWT com o frontend Angular em `backend/src/` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [ ] T046 Atualizar documentação final de operação integrada (roteiro de teste por perfil para `H1`–`H10`, credenciais/fluxos de demonstração, proxy local `:4200` → `:8081` e execução Docker dos 3 contêineres) em `specs/002-unibiblioteca-web-interface/quickstart.md` e `docs/guia-integracao-frontend.md` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)
- [ ] T047 Executar verificação objetiva final de compilação/build de produção e suíte de testes do Angular (`cd frontend && npm test -- --watch=false && npm run build -- --configuration production`) junto à validação do `compose.yaml` encerrando a Fase 6 em `frontend/` e `compose.yaml` (Perfis: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` | Histórias: `H1`–`H10`)

> **Checkpoint & Verificação Objetiva da Fase 6 (Encerramento do Projeto)**:
> - Comandos:
>   1. `Set-Location frontend; npm test -- --watch=false`
>   2. `Set-Location frontend; npm run build -- --configuration production`
>   3. `Set-Location backend; .\mvnw.cmd test`
>   4. `docker compose config --quiet`
> - Critério de aprovação: Build de produção Angular limpo (`exit code 0`), 100% dos testes de frontend e backend aprovados, conformidade constitucional do `/backend` intacta e rastreabilidade `H1`–`H10` validada para `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO` e `ROLE_ADMIN`.

---

## Dependências e Ordem de Execução

### Ordem Estrita das 6 Fases (Princípio Constitucional V — NON-NEGOTIABLE)

1. **Fase 1 (Estrutura e Login JWT)** → Pré-requisito fundacional bloqueante para todas as demais fases (`US1`).
2. **Fase 2 (Módulo de Obras e Acervo)** → Depende da Fase 1; entrega a consulta paginada, filtros, dashboard e ficha da obra (`US2` / `H1`, `H3`).
3. **Fase 3 (Módulo de Empréstimos, Reservas e Multas)** → Depende das Fases 1 e 2; entrega as transações acadêmicas, docentes e de balcão (`US2`, `US3`, `US4`, `US5` / `H1`–`H8`).
4. **Fase 4 (Controle Visual de Permissões, Admin e Tratamento de Erros)** → Depende das Fases 1 a 3; consolida `*appHasRole`, `httpErrorInterceptor` (`400`/`401`/`403`/`404`/`409`) e os módulos de `ROLE_ADMIN` (`US1`, `US6` / `H9`, `H10` e blindagem transversal `H1`–`H10`).
5. **Fase 5 (Dockerfile Nginx e `compose.yaml` com 3 Serviços)** → Depende do build funcional das Fases 1 a 4 para empacotamento produtivo.
6. **Fase 6 (Validação Final Integrada)** → Depende da conclusão das Fases 1 a 5; valida testes automatizados, build final e integração ponta a ponta.

### Oportunidades de Paralelismo Intra-Fase (`[P]`)

- **Fase 1**: `T002` (`proxy.conf.json`), `T003` (tokens CSS Figma) e `T004` (models base) podem ser executadas em paralelo após `T001`; `T006` (`jwtInterceptor`) e `T007` (`Guards`) em paralelo após `T005`.
- **Fase 2**: `T012` (`acervo.models.ts`) e `T014` (componentes visuais compartilhados) podem rodar em paralelo antes da montagem das páginas `T015`–`T017`.
- **Fase 3**: `T020` (models de circulação/conta) e `T022` (`ContaAdminService`) podem rodar em paralelo com `T021` (`CirculacaoService`).
- **Fase 4**: `T030` (`NotificationService`/Toast), `T032` (`HasRoleDirective`) e `T033` (models/endpoints admin) podem rodar em paralelo antes das telas `T034`–`T037`.
- **Fase 5**: `T039` (`nginx.conf`) e `T040` (`Dockerfile`/`.dockerignore`) podem ser criados em paralelo antes da atualização do `compose.yaml` (`T041`).
- **Fase 6**: `T043` (testes de segurança/interceptors) e `T044` (testes de componentes/regras visuais) podem rodar em paralelo.

---

## Estratégia de Implementação

### Execução Controlada por Fase (Obrigatória)
- Em cada comando `/speckit-implement`, implementar **exclusivamente** as tarefas da fase solicitada pelo usuário.
- Executar obrigatoriamente a tarefa final de verificação de compilação/build do Angular (`npm run build -- --configuration production`) da fase ativa e corrigir qualquer erro de tipagem, template ou estilo antes de concluir.
- **Parar imediatamente** após reportar o resultado da verificação e aguardar instrução explícita para iniciar a próxima fase.

### Escopo MVP Recomendado
- **Incremento 1 (Acesso + Descoberta)**: Fases 1 e 2 (`US1` + `US2` / `H1` consulta).
- **Incremento 2 (Operação Completa Acadêmica e Balcão)**: Fase 3 (`US2`–`US5` / `H1`–`H8`).
- **Incremento 3 (Governança RBAC, Resiliência HTTP e Produção Docker)**: Fases 4, 5 e 6 (`US6` / `H9`–`H10` + 3 contêineres).


link figma: https://www.figma.com/design/WMRzFawOIKHkleeezuCe4d/UniBiblioteca-%E2%80%93-Interface-e-Prot%C3%B3tipo?node-id=0-1&p=f&t=DPlFcnhonco1ufJs-0

link relatorio tecnico: https://docs.google.com/document/d/1e7RnfhULB0hSsbndpNMXZMiPRD2W7tOx/edit?usp=sharing&ouid=110081650352656876530&rtpof=true&sd=true
