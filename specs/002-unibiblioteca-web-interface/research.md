# Research & Frontend Architecture Decisions: UniBiblioteca Web (Angular)

**Feature**: `002-unibiblioteca-web-interface`
**Date**: 2026-12-08
**Figma Source**: `WMRzFawOIKHkleeezuCe4d` (*UniBiblioteca – Interface e Protótipo*, Page `0:1`)

---

## 1. Inspeção do Protótipo Figma e Extração de Design Tokens

- **Decision**: Adotar CSS Custom Properties globais (`styles.css`) baseadas fielmente nos valores extraídos dos frames do Figma (`2:2`, `2:6`, `2:11`, `2:16` e biblioteca `2:21 UniBiblioteca · Componentes locais`), sem depender de frameworks de componentes pesados que descaracterizem a identidade editorial do protótipo.
- **Tokens Extraídos do Figma**:
  - **Tipografia**: Família `'Inter', sans-serif` (pesos `400 Regular`, `500 Medium`, `600 SemiBold`, `700 Bold`).
  - **Paleta Institucional**:
    - Azul Marinho Primário (marca, painel institucional de login e botões primários): `#163b65`
    - Tinta de Títulos / Texto Principal: `#142d49`
    - Azul de Destaque / Ícones da Marca: `#2878b5` e `#236596`
    - Azul Claro Institucional (subtítulos sobre fundo escuro): `#bcd7f0` e `#8fc6f0`
    - Superfície de Fundo da Aplicação: `#f4f7fb`
    - Superfície de Cartões, Tabelas e Inputs: `#ffffff` com borda `1px solid #dce6f0`
    - Texto Secundário / Placeholders: `#526981`
    - Realces de Indicadores: `#e8f2fa` (empréstimos/acervo), `#e9eef9` (reservas), `#fff0df` / `#fff0e0` com texto `#875014` / `#8e501d` (indisponível / em atraso) e verde semântico `#e7f6ed` / `#1d6b3f` (disponível / no prazo / multa paga).
  - **Geometria e Layout**:
    - Tela `01 · Login` (`2:2`): layout bipartido `650px` (painel institucional `#163b65` com ilustração editorial de livros) + área de acesso `#f4f7fb` com formulário centralizado de `416px`.
    - Shell Autenticado (`2:6`, `2:11`, `2:16`): barra lateral esquerda fixa de `248px`, cabeçalho superior de `76px` (breadcrumb + notificações + conta acadêmica) e área útil fluida com cartões de `border-radius: 12px`, inputs de `48px` (`radius: 9px`) e botões de `44px` (`radius: 9px`).
- **Rationale**: Reproduz com alta fidelidade o design autoral do Figma mantendo CSS limpo, leve e responsivo.
- **Alternatives considered**:
  - *Angular Material padrão*: imporia estética Material Design divergente dos cartões editoriais, bordas `#dce6f0` e capas tipográficas do protótipo.

## 2. Versão do Angular, Componentes Standalone e Reatividade

- **Decision**: Utilizar **Angular 19+ (Standalone Components por padrão)** sobre **Node.js 22 LTS** (`v22.12.0` disponível no ambiente), `ReactiveFormsModule` para validação tipada de formulários, `provideRouter` com *lazy-loading* (`loadComponent`), `provideHttpClient(withInterceptors([...]))` e **Angular Signals** para estado reativo de sessão, carregamento e notificações.
- **Rationale**: Componentes *standalone* eliminam `NgModule`s verbosos, alinham-se ao requisito explícito do plano e tornam cada tela (Login, Catálogo, Balcão, Minha Conta e Administração) autocontida, didática e fácil de testar.
- **Alternatives considered**:
  - *Arquitetura legada baseada em `NgModule`*: obsoleta no Angular moderno e contrária ao requisito de componentes standalone.
  - *NgRx Store*: complexidade excessiva para o escopo; `AuthService` + `NotificationService` com Angular Signals atendem com muito menos boilerplate.

## 3. Integração HTTP, Proxy de Desenvolvimento e Reverse Proxy Nginx em Produção

- **Decision**: Padronizar a URL base de chamadas HTTP do Angular como caminho relativo **`/api`**:
  - **Em desenvolvimento (`ng serve` na porta `4200`)**: `frontend/proxy.conf.json` redireciona `/api` para `http://localhost:8081` (`changeOrigin: true`, `secure: false`).
  - **Em produção (`compose.yaml`)**: o container `frontend` (Nginx) serve os arquivos estáticos do build Angular na porta `80` (mapeada na porta `4200:80` ou `80:80`) e faz `proxy_pass http://api:8081/api/;` para qualquer requisição `/api/`.
- **Rationale**: Unificar a base `/api` elimina problemas de CORS entre containers no Docker Compose, cumpre o requisito explícito de proxy local para `:8081` e mantém o mesmo artefato compatível com qualquer host.
- **Alternatives considered**:
  - *Hardcode de `http://localhost:8081/api` no código*: exigiria recompilação por ambiente e falharia quando acessado de outro host na rede Docker.

## 4. Segurança no Frontend: `AuthService`, `jwtInterceptor` e `Route Guards`

- **Decision**:
  - **`AuthService`**: autentica via `POST /api/auth/token`, armazena `TokenResponseDTO` em `localStorage` (`unibiblioteca.auth`), decodifica o payload JWT (`exp`, `idUsuario`, `matricula`, `roles`) para verificar expiração local e expõe signals computados (`usuarioAtual`, `perfilAtual`, `estaAutenticado`, `possuiRole(...)`).
  - **`jwtInterceptor` (`HttpInterceptorFn`)**: anexa `Authorization: Bearer <accessToken>` em todas as requisições para `/api/**` quando houver token válido (exceto `POST /api/auth/token`).
  - **`httpErrorInterceptor` (`HttpInterceptorFn`)**: intercepta respostas `400`, `401`, `403`, `404` e `409`, extraindo o contrato `ErroRespostaDTO` do Spring Boot (`mensagem` e `camposInvalidos`); em `401` fora da rota de login, limpa a sessão e redireciona para `/login`.
  - **Guards Funcionais (`CanActivateFn`)**: `authGuard` protege rotas autenticadas e `roleGuard` valida `route.data['roles']` contra `ROLE_ADMIN`, `ROLE_FUNCIONARIO`, `ROLE_PROFESSOR` e `ROLE_ALUNO`.
- **Rationale**: Usa a API funcional moderna do Angular Router e `HttpClient`, garantindo segurança de navegação combinada com bloqueio visual preventivo nos templates.
- **Alternatives considered**:
  - *Guards baseados em classes (`CanActivate` interface)*: depreciados nas versões atuais do Angular em favor de `CanActivateFn`.

## 5. Criação do Projeto `/frontend` sem Repositório Git Aninhado

- **Decision**: Inicializar o projeto Angular diretamente na pasta `/frontend` existente com `--skip-git` (ou estrutura limpa equivalente gerenciada pelo Git raiz do monorepositório).
- **Rationale**: Preserva um único histórico Git na raiz do monorepositório junto ao `/backend`, `/docs`, `/specs` e `compose.yaml`.
- **Alternatives considered**:
  - *Git submodules*: desnecessário e propenso a erros operacionais em projetos acadêmicos monorepo.
