# Frontend Data Model & Component Mapping: UniBiblioteca Web (Angular)

**Feature**: `002-unibiblioteca-web-interface`
**Directory**: `/frontend/src/app`
**Date**: 2026-12-08

---

## 1. Tipos e Enumerações TypeScript (`frontend/src/app/core/models/`)

Espelham fielmente os enums e DTOs `record` do backend Spring Boot (`br.edu.uea.unibiblioteca.dto`):

```typescript
export type RoleUsuario = 'ROLE_ALUNO' | 'ROLE_PROFESSOR' | 'ROLE_FUNCIONARIO' | 'ROLE_ADMIN';
export type TipoUsuario = 'ALUNO' | 'PROFESSOR' | 'FUNCIONARIO' | 'ADMIN';
export type StatusConta = 'ATIVA' | 'BLOQUEADA' | 'INATIVA';
export type StatusExemplar = 'DISPONIVEL' | 'EMPRESTADO' | 'RESERVADO' | 'INDISPONIVEL';
export type StatusEmprestimo = 'ATIVO' | 'ATRASADO' | 'CONCLUIDO';
export type StatusReserva = 'ATIVA' | 'ATENDIDA' | 'CANCELADA' | 'EXPIRADA';
export type StatusPagamento = 'PENDENTE' | 'PAGA';
export type StatusSugestao = 'PENDENTE' | 'APROVADA' | 'REJEITADA';
```

---

## 2. Interfaces DTO de Integração REST

| Interface TypeScript | DTO `record` Correspondente no Backend | Campos Principais |
|----------------------|----------------------------------------|-------------------|
| `LoginRequest` | `LoginRequestDTO` | `email: string` (aceita e-mail ou matrícula via `@JsonAlias`), `senha: string` |
| `TokenResponse` | `TokenResponseDTO` | `accessToken`, `tokenType`, `expiresIn`, `idUsuario`, `nome`, `perfil: RoleUsuario` |
| `PaginaResponse<T>` | `PaginaResponseDTO<T>` | `conteudo: T[]`, `paginaAtual`, `tamanhoPagina`, `totalElementos`, `totalPaginas`, `ultima` |
| `ErroResposta` | `ErroRespostaDTO` | `timestamp`, `status`, `erro`, `mensagem`, `caminho`, `camposInvalidos: { campo: string; mensagem: string }[]` |
| `ObraRequest` / `ObraResponse` | `ObraRequestDTO` / `ObraResponseDTO` | `idObra`, `titulo`, `autor`, `isbn`, `editora`, `categoria`, `totalExemplares`, `exemplaresDisponiveis` |
| `ExemplarRequest` / `ExemplarResponse` | `ExemplarRequestDTO` / `ExemplarResponseDTO` | `idExemplar`, `codigoEtiqueta`, `status: StatusExemplar`, `idObra`, `tituloObra`, `isbnObra` |
| `ReservaRequest` / `ReservaResponse` | `ReservaRequestDTO` / `ReservaResponseDTO` | `idReserva`, `idUsuario`, `nomeUsuario`, `matriculaUsuario`, `idObra`, `tituloObra`, `dataReserva`, `posicaoFila`, `status` |
| `EmprestimoRequest` / `DevolucaoBalcaoRequest` / `EmprestimoResponse` | `EmprestimoRequestDTO` / `DevolucaoBalcaoRequestDTO` / `EmprestimoResponseDTO` | `idEmprestimo`, `idUsuario`, `nomeUsuario`, `matriculaUsuario`, `idExemplar`, `codigoEtiqueta`, `idObra`, `tituloObra`, `dataEmprestimo`, `dataDevolucaoPrevista`, `dataDevolucaoEfetiva`, `qtdRenovacoes`, `status`, `multa: MultaResponse \| null` |
| `MultaResponse` | `MultaResponseDTO` | `idMulta`, `idEmprestimo`, `idUsuario`, `nomeUsuario`, `matriculaUsuario`, `tituloObra`, `valor`, `dataGeracao`, `dataPagamento`, `statusPagamento` |
| `HistoricoDebitosResponse` | `HistoricoDebitosResponseDTO` | `usuario`, `emprestimosAtivos`, `historicoEmprestimos`, `multas`, `totalMultasPendentes` |
| `SugestaoAquisicaoRequest` / `SugestaoAquisicaoResponse` | `SugestaoAquisicaoRequestDTO` / `SugestaoAquisicaoResponseDTO` | `idSugestao`, `idProfessor`, `nomeProfessor`, `titulo`, `autor`, `editora`, `edicao`, `disciplina`, `status`, `dataSugestao` |
| `ParametroCirculacaoRequest` / `ParametroCirculacaoResponse` | `ParametroCirculacaoRequestDTO` / `ParametroCirculacaoResponseDTO` | `taxaMultaDiaria`, `prazoDiasAluno`, `limiteObrasAluno`, `prazoDiasProfessor`, `limiteObrasProfessor`, `prazoRenovacaoDias`, `limiteMaxRenovacoes`, `atualizadoEm` |
| `UsuarioRequest` / `UsuarioResponse` | `UsuarioRequestDTO` / `UsuarioResponseDTO` | `idUsuario`, `nome`, `email`, `matricula`, `tipoUsuario`, `statusConta` (+ `senha` no cadastro) |

---

## 3. Mapeamento Figma → Componentes Angular Standalone

| Frame / Símbolo no Figma (`WMRzFawOIKHkleeezuCe4d`) | Componente Angular Standalone | Rota / Uso | Perfis com Acesso |
|----------------------------------------------------|-------------------------------|------------|-------------------|
| `2:2` `01 · Login` (`Painel institucional` + `Formulário de login`) | `LoginComponent` (`features/auth/login/`) | `/login` | Público (redireciona se já autenticado) |
| Shell (`2:7` `Navegação lateral` `248px` + `2:9` `Cabeçalho superior` `76px`) | `AppShellComponent`, `SidebarComponent`, `TopbarComponent` (`shared/layout/`) | Layout pai das rotas autenticadas | Todos os autenticados (itens filtrados por `ROLE_*`) |
| `2:6` `02 · Dashboard do aluno` (`Saudação`, `Indicadores`, `Próximas devoluções`, `Livros em destaque`) | `DashboardComponent` (`features/dashboard/`) | `/inicio` | `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` (atalhos e indicadores adaptados ao perfil) |
| `2:11` `03 · Catálogo de livros` (`Pesquisa e filtros`, `Livro / Disponível`, `Livro / Indisponível`) | `CatalogoObrasComponent` (`features/acervo/catalogo-obras/`) | `/catalogo` | Todos os autenticados (ações de reserva p/ `ALUNO`/`PROFESSOR`; botão "Nova Obra" visível p/ `FUNCIONARIO`/`ADMIN`) |
| `2:16` `04 · Detalhes do livro` (`Ficha bibliográfica` + `Disponibilidade / Reserva` `2:6180`) | `ObraDetalheComponent` (`features/acervo/obra-detalhe/`) | `/catalogo/:idObra` | Todos os autenticados (botão `Reservar` habilitado somente quando `exemplaresDisponiveis === 0` e perfil `ALUNO`/`PROFESSOR` sem multa pendente) |
| Seções `Meus Empréstimos`, `Minhas Reservas`, `Histórico`, `Multas` (`2:5087`–`2:5100`) | `MinhaContaComponent` (`features/minha-conta/`) com abas/visões de Empréstimos (`+7 dias`), Reservas, Histórico e Débitos | `/minha-conta` (e rotas diretas `/meus-emprestimos`, `/minhas-reservas`, `/historico`, `/minhas-multas`) | `ROLE_ALUNO`, `ROLE_PROFESSOR` |
| Extensão docente do Design System `2:21` | `SugestaoAquisicaoComponent` (`features/docente/sugestao-aquisicao/`) | `/sugestoes` | `ROLE_PROFESSOR` (envio + próprias sugestões); leitura operacional para `ROLE_FUNCIONARIO` / `ROLE_ADMIN` |
| Extensão operacional do Design System `2:21` | `BalcaoEmprestimosComponent` (`features/balcao/`) — abas Retirada Física, Devolução Física, Baixa de Multas e Notificar Atrasos | `/balcao` | `ROLE_FUNCIONARIO` |
| Extensão administrativa do Design System `2:21` | `GestaoAcervoComponent`, `GestaoUsuariosComponent`, `ParametrosRelatoriosComponent` (`features/admin/`) | `/admin/acervo`, `/admin/usuarios`, `/admin/parametros` | `ROLE_ADMIN` (e `ROLE_FUNCIONARIO` em `/admin/acervo` conforme RBAC da API) |
| Componentes visuais compartilhados (`2:21`) | `EditorialCoverComponent`, `StatusPillComponent`, `KpiCardComponent`, `PaginationComponent`, `FeedbackToastComponent`, `HasRoleDirective` (`*appHasRole`) | Reutilizados em todas as telas | Todos |

---

## 4. Regras de Estado Visual e Bloqueio Preventivo na UI

1. **Botão "Reservar" (`ObraDetalheComponent` / `CatalogoObrasComponent`)**:
   - Exibido para `ROLE_ALUNO` e `ROLE_PROFESSOR`.
   - `[disabled]="obra.exemplaresDisponiveis > 0 || possuiMultaPendente() || carregandoReserva()"` com *tooltip*/legenda clara ("Disponível para retirada no balcão" quando `> 0`; "Regularize multas pendentes para reservar" quando inadimplente).
2. **Botão "Renovar (+7 dias)" (`MinhaContaComponent`)**:
   - Exibido em empréstimos `status === 'ATIVO'`.
   - `[disabled]="emp.qtdRenovacoes >= 3 || estaVencido(emp) || possuiMultaPendente() || renovandoId() === emp.idEmprestimo"` com legenda indicando `3/3 renovações utilizadas`, `Empréstimo em atraso` ou `Débito pendente`.
3. **Botão "Baixar Multa" (`BalcaoEmprestimosComponent`)**:
   - Visível exclusivamente para `ROLE_FUNCIONARIO` e habilitado apenas quando `multa.statusPagamento === 'PENDENTE'`.
4. **Menus e Rotas**:
   - `SidebarComponent` filtra dinamicamente os links usando `AuthService.possuiAlgumaRole(...)`, e `roleGuard` bloqueia acesso via URL exibindo aviso `403` e redirecionando para `/inicio`.
