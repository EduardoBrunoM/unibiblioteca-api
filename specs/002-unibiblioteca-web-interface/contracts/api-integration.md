# Frontend ↔ Spring Boot REST Integration Contract

**Feature**: `002-unibiblioteca-web-interface`
**Backend Base URL (Local)**: `http://localhost:8081/api`
**Frontend Proxy Path**: `/api/**` → `http://localhost:8081/api/**` (`frontend/proxy.conf.json` em `dev`; Nginx `proxy_pass http://api:8081/api/` em `prod`)

---

## 1. Configuração do Proxy Local (`frontend/proxy.conf.json`)

```json
{
  "/api": {
    "target": "http://localhost:8081",
    "secure": false,
    "changeOrigin": true,
    "logLevel": "info"
  }
}
```

---

## 2. Mapeamento Serviços Angular → Endpoints Spring Boot

### 2.1 `AuthService` (`/api/auth`)
| Método Angular | HTTP / Rota Backend | Payload / Query | Retorno | Regra / Tratamento |
|----------------|---------------------|-----------------|---------|--------------------|
| `login(credenciais)` | `POST /api/auth/token` | `LoginRequest { email, senha }` | `TokenResponse` | Salva sessão em `localStorage`, atualiza signals e navega para `/inicio`. `401` exibe alerta no formulário. |
| `carregarPerfilAtual()` | `GET /api/auth/me` | Header `Bearer` | `UsuarioResponse` | Sincroniza dados cadastrais do usuário logado. |
| `logout()` | Local | — | `void` | Remove token, reseta signals e navega para `/login`. |

### 2.2 `AcervoService` (`/api/obras` e `/api/exemplares`)
| Método Angular | HTTP / Rota Backend | Payload / Query | Retorno | Roles Exigidas |
|----------------|---------------------|-----------------|---------|----------------|
| `pesquisarObras(filtros)` | `GET /api/obras` | `?titulo=&autor=&isbn=&categoria=&page=0&size=20&sort=titulo,asc` | `PaginaResponse<ObraResponse>` | Pública / Autenticados |
| `buscarObraPorId(idObra)` | `GET /api/obras/{idObra}` | — | `ObraResponse` | Pública / Autenticados |
| `cadastrarObra(dto)` | `POST /api/obras` | `ObraRequest` | `ObraResponse` | `ROLE_ADMIN`, `ROLE_FUNCIONARIO` |
| `atualizarObra(idObra, dto)` | `PUT /api/obras/{idObra}` | `ObraRequest` | `ObraResponse` | `ROLE_ADMIN`, `ROLE_FUNCIONARIO` |
| `listarExemplares(filtros)` | `GET /api/exemplares` | `?idObra=&codigoEtiqueta=&status=&page=0&size=20` | `PaginaResponse<ExemplarResponse>` | Pública / Autenticados |
| `cadastrarExemplar(dto)` | `POST /api/exemplares` | `ExemplarRequest` | `ExemplarResponse` | `ROLE_ADMIN`, `ROLE_FUNCIONARIO` |

### 2.3 `CirculacaoService` (`/api/emprestimos`, `/api/reservas`, `/api/multas`)
| Método Angular | HTTP / Rota Backend | Payload / Query | Retorno | Roles Exigidas |
|----------------|---------------------|-----------------|---------|----------------|
| `solicitarReserva(idUsuario, idObra)` | `POST /api/reservas` | `ReservaRequest { idUsuario, idObra }` | `ReservaResponse` | `ROLE_ALUNO`, `ROLE_PROFESSOR` |
| `listarReservas(filtros)` | `GET /api/reservas` | `?idUsuario=&idObra=&status=&page=0&size=20` | `PaginaResponse<ReservaResponse>` | Autenticados |
| `cancelarReserva(idReserva, idUsuario?)` | `PATCH /api/reservas/{idReserva}/cancelar` | `?idUsuario=` | `ReservaResponse` | Titular ou `FUNCIONARIO`/`ADMIN` |
| `registrarEmprestimoBalcao(dto)` | `POST /api/emprestimos/balcao` | `EmprestimoRequest { matriculaUsuario, codigoEtiqueta }` | `EmprestimoResponse` | `ROLE_FUNCIONARIO` |
| `renovarEmprestimo(idEmprestimo)` | `PATCH /api/emprestimos/{idEmprestimo}/renovar` | — (usa `idUsuario` do JWT) | `EmprestimoResponse` | `ROLE_ALUNO`, `ROLE_PROFESSOR` |
| `devolverPorId(idEmprestimo)` | `PATCH /api/emprestimos/{idEmprestimo}/devolver` | — | `EmprestimoResponse` | `ROLE_FUNCIONARIO` |
| `devolverPorEtiqueta(codigoEtiqueta)` | `POST /api/emprestimos/devolucao-balcao` | `DevolucaoBalcaoRequest { codigoEtiqueta }` | `EmprestimoResponse` | `ROLE_FUNCIONARIO` |
| `notificarAtrasos()` | `POST /api/emprestimos/notificar-atrasos` | — | `NotificacaoAtrasoResponse` | `ROLE_FUNCIONARIO` |
| `listarEmprestimos(filtros)` | `GET /api/emprestimos` | `?matricula=&codigoEtiqueta=&categoria=&status=&dataInicio=&dataFim=&page=0&size=20` | `PaginaResponse<EmprestimoResponse>` | `ROLE_FUNCIONARIO`, `ROLE_ADMIN` |
| `listarMultas(filtros)` | `GET /api/multas` | `?idUsuario=&matricula=&statusPagamento=&page=0&size=20` | `PaginaResponse<MultaResponse>` | `ROLE_FUNCIONARIO`, `ROLE_ADMIN` |
| `baixarMulta(idMulta)` | `PATCH /api/multas/{idMulta}/baixar` | — | `MultaResponse` | `ROLE_FUNCIONARIO` |

### 2.4 `ContaAdminService` (`/api/usuarios`, `/api/sugestoes-aquisicao`, `/api/parametros`, `/api/relatorios`)
| Método Angular | HTTP / Rota Backend | Payload / Query | Retorno | Roles Exigidas |
|----------------|---------------------|-----------------|---------|----------------|
| `obterHistoricoEDebitos(idUsuario)` | `GET /api/usuarios/{idUsuario}/historico-debitos` | — | `HistoricoDebitosResponse` | `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` |
| `listarUsuarios(filtros)` | `GET /api/usuarios` | `?nome=&matricula=&tipoUsuario=&statusConta=&page=0&size=20` | `PaginaResponse<UsuarioResponse>` | `ROLE_FUNCIONARIO`, `ROLE_ADMIN` |
| `cadastrarUsuario(dto)` | `POST /api/usuarios` | `UsuarioRequest` | `UsuarioResponse` | `ROLE_FUNCIONARIO`, `ROLE_ADMIN` |
| `enviarSugestao(dto)` | `POST /api/sugestoes-aquisicao` | `SugestaoAquisicaoRequest` | `SugestaoAquisicaoResponse` | `ROLE_PROFESSOR` |
| `listarSugestoes(filtros)` | `GET /api/sugestoes-aquisicao` | `?idProfessor=&disciplina=&status=&page=0&size=20` | `PaginaResponse<SugestaoAquisicaoResponse>` | `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN` |
| `obterParametros()` | `GET /api/parametros` | — | `ParametroCirculacaoResponse` | `ROLE_FUNCIONARIO`, `ROLE_ADMIN` |
| `atualizarParametros(dto)` | `PUT /api/parametros` | `ParametroCirculacaoRequest` | `ParametroCirculacaoResponse` | `ROLE_ADMIN` |
| `exportarRelatorio(inicio, fim, formato, categoria?)` | `GET /api/relatorios/circulacao` | `?dataInicio=&dataFim=&formato=PDF\|CSV&categoria=` (`responseType: 'blob'`) | `Blob` | `ROLE_ADMIN` |

---

## 3. Política de Tratamento Padronizado de Erros HTTP na Interface

| Código HTTP | Origem no Backend | Comportamento do `httpErrorInterceptor` + Componentes |
|-------------|-------------------|-------------------------------------------------------|
| **`400 Bad Request`** | `@Valid` (`camposInvalidos`) ou `ParametroInvalidoException` | Exibe `mensagem` principal e mapeia `camposInvalidos` diretamente nos alertas do formulário ativo. |
| **`401 Unauthorized`** | Token ausente/expirado ou `CredenciaisInvalidasException` | Na tela `/login`: exibe "E-mail/matrícula ou senha inválidos". Em rotas autenticadas: limpa sessão, avisa "Sua sessão expirou" e redireciona para `/login`. |
| **`403 Forbidden`** | Spring Security RBAC (`insufficient_scope`) | Exibe notificação "Seu perfil não possui permissão para esta operação" e redireciona em caso de navegação bloqueada. |
| **`404 Not Found`** | `RecursoNaoEncontradoException` | Exibe alerta informativo contextual (ex.: matrícula ou código de etiqueta não localizado no acervo). |
| **`409 Conflict`** | `RegraNegocioException` | Exibe em destaque a regra exata retornada em `erro.mensagem` (ex.: multa pendente, limite de 3 renovações, reserva ativa de outro leitor, exemplar indisponível). |
| **`0 / 5xx`** | Servidor offline ou falha inesperada | Exibe banner de indisponibilidade de conexão orientando verificar se a API (`:8081`) está ativa. |
