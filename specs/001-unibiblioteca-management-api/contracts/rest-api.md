# REST API Contracts: Plataforma UniBiblioteca API

**Feature**: `001-unibiblioteca-management-api`
**Base Path**: `/api`
**OpenAPI / Swagger UI**: `/swagger-ui.html` e `/v3/api-docs` (`springdoc-openapi-starter-webmvc-ui` `3.2.0`)
**Default Pagination**: `page=0`, `size=20` (paginação executada no banco via `Pageable` + `Specification`)

---

## 1. Convenções Globais de Contrato

### 1.1 Envelope de Paginação (`record PaginaResponseDTO<T>`)
```json
{
  "conteudo": [],
  "paginaAtual": 0,
  "tamanhoPagina": 20,
  "totalElementos": 42,
  "totalPaginas": 3,
  "ultima": false
}
```

### 1.2 Contrato Padronizado de Erros (`record ErroRespostaDTO`)
Todos os erros de negócio e validação retornam JSON estruturado:
```json
{
  "timestamp": "2026-12-06T21:30:00",
  "status": 409,
  "erro": "Conflito de Regra de Negócio",
  "mensagem": "Reserva permitida apenas quando a obra possuir 0 exemplares disponíveis.",
  "caminho": "/api/reservas",
  "camposInvalidos": []
}
```
- **`400 Bad Request`**: Violação de Bean Validation (`@NotBlank`, `@Positive`, `@Email`, etc.), parâmetros de filtro/data inválidos (ex.: `dataFim < dataInicio`) ou JSON malformado.
- **`401 Unauthorized`**: Token Bearer JWT ausente, expirado ou assinatura inválida.
- **`403 Forbidden`**: Usuário autenticado sem a `ROLE_*` exigida pelo endpoint ou tentando acessar recursos exclusivos de outro usuário.
- **`404 Not Found`**: Recurso não encontrado por identificador, matrícula ou código de etiqueta (`RecursoNaoEncontradoException`).
- **`409 Conflict`**: Violação de estado ou invariante de negócio (`RegraNegocioException`: exemplar indisponível, multa pendente, conta bloqueada, limite de empréstimos atingido, reserva com exemplar disponível, reserva duplicada, mais de 3 renovações, renovação de obra reservada por terceiro, duplicidade de ISBN/matrícula/etiqueta).

---

## 2. Matriz de Endpoints e Controle de Acesso (RBAC)

### 2.1 Autenticação (`AuthController` — `/api/auth`)
| Método | Rota | Perfis Permitidos | Descrição / Contrato |
|--------|------|-------------------|----------------------|
| `POST` | `/api/auth/login` | Público | Recebe `LoginRequestDTO(email, senha)` e retorna `TokenResponseDTO(accessToken, tokenType, expiresIn, idUsuario, nome, perfil)`. |
| `GET` | `/api/auth/me` | Autenticado (todos) | Retorna `UsuarioResponseDTO` do usuário autenticado a partir do JWT. |

---

### 2.2 Acervo: Obras e Exemplares (`ObraController`, `ExemplarController` — H1)
| Método | Rota | Perfis Permitidos | Descrição / Contrato |
|--------|------|-------------------|----------------------|
| `GET` | `/api/obras` | `ALUNO`, `PROFESSOR`, `FUNCIONARIO`, `ADMIN` | **H1**: Lista paginada (`size=20`) com filtros dinâmicos via `Specification`: `?titulo=&autor=&isbn=&categoria=&page=0&size=20&sort=titulo,asc`. Retorna `PaginaResponseDTO<ObraResumoResponseDTO>` incluindo `totalExemplares` e `exemplaresDisponiveis`. |
| `GET` | `/api/obras/{idObra}` | `ALUNO`, `PROFESSOR`, `FUNCIONARIO`, `ADMIN` | Detalha a obra e seus exemplares (`404` se inexistente). |
| `POST` | `/api/obras` | `FUNCIONARIO`, `ADMIN` | Cadastra nova obra (`ObraRequestDTO`) — `201 Created` (`409` se ISBN já existir). |
| `PUT` | `/api/obras/{idObra}` | `FUNCIONARIO`, `ADMIN` | Atualiza dados bibliográficos da obra. |
| `POST` | `/api/exemplares` | `FUNCIONARIO`, `ADMIN` | Cadastra exemplar físico (`ExemplarRequestDTO(idObra, codigoEtiqueta)`) — `201 Created` (`409` se etiqueta duplicada). |
| `GET` | `/api/exemplares` | `FUNCIONARIO`, `ADMIN` | Lista paginada (`size=20`) com filtros opcionais `?idObra=&codigoEtiqueta=&status=`. |

---

### 2.3 Reservas (`ReservaController` — H1)
| Método | Rota | Perfis Permitidos | Descrição / Contrato |
|--------|------|-------------------|----------------------|
| `POST` | `/api/reservas` | `ALUNO`, `PROFESSOR` | **H1**: Solicita reserva (`ReservaRequestDTO(idObra)`). Retorna `201 Created` com `ReservaResponseDTO` (`posicaoFila`, `status=ATIVA`). Retorna `409` se houver exemplar `DISPONIVEL`, multa `PENDENTE`, conta não `ATIVA` ou reserva/empréstimo ativo para a mesma obra. |
| `GET` | `/api/reservas/minhas` | `ALUNO`, `PROFESSOR` | Lista paginada (`size=20`) das reservas do usuário autenticado. |
| `GET` | `/api/reservas` | `FUNCIONARIO`, `ADMIN` | Lista paginada (`size=20`) com filtros via `Specification` (`?idObra=&idUsuario=&status=`). |
| `PATCH` | `/api/reservas/{idReserva}/cancelar` | `ALUNO`, `PROFESSOR`, `FUNCIONARIO`, `ADMIN` | Cancela reserva `ATIVA` (próprio titular ou equipe) e reordena `posicaoFila` das reservas seguintes. |

---

### 2.4 Empréstimos, Renovações, Devoluções e Notificações (`EmprestimoController` — H2, H3, H4, H6, H7, H8)
| Método | Rota | Perfis Permitidos | Descrição / Contrato |
|--------|------|-------------------|----------------------|
| `POST` | `/api/emprestimos/balcao` | `FUNCIONARIO`, `ADMIN` | **H6 e H4**: Registra empréstimo presencial via `EmprestimoBalcaoRequestDTO(matriculaUsuario, codigoEtiqueta)`. Calcula prazo conforme perfil (`30` dias / até `5` obras para `ROLE_PROFESSOR`; parâmetros vigentes para `ROLE_ALUNO`). Retorna `201 Created` ou `404`/`409`. |
| `PATCH` | `/api/emprestimos/{idEmprestimo}/renovar` | `ALUNO`, `PROFESSOR` | **H2**: Renovação online do próprio empréstimo (`+7` dias corridos, até `3` renovações consecutivas). Retorna `409` se houver reserva `ATIVA` de terceiro para a obra, se `qtdRenovacoes >= 3`, se já vencido ou se o usuário tiver multa `PENDENTE`. |
| `PATCH` | `/api/emprestimos/{idEmprestimo}/devolver` | `FUNCIONARIO`, `ADMIN` | **H7**: Registra devolução física (também aceita devolução por etiqueta `POST /api/emprestimos/devolucao-balcao` com `DevolucaoBalcaoRequestDTO(codigoEtiqueta)`). Calcula atraso automaticamente, gera `Multa` (`dias × taxaDiaria`) se vencido e retorna `DevolucaoResponseDTO` detalhando empréstimo e eventual multa gerada. |
| `POST` | `/api/emprestimos/notificar-atrasos` | `FUNCIONARIO`, `ADMIN` | **H8**: Executa sob demanda a mesma rotina diária agendada (`@Scheduled`) que localiza empréstimos vencidos há `> 24h`, marca como `ATRASADO` e envia alerta por e-mail sem duplicidade diária, retornando `NotificacaoAtrasoResumoDTO(totalProcessados, emailsEnviados)`. |
| `GET` | `/api/emprestimos` | `FUNCIONARIO`, `ADMIN` | Lista paginada (`size=20`) com filtros dinâmicos (`Specification`): `?matricula=&isbn=&categoria=&status=&dataInicio=&dataFim=`. |

---

### 2.5 Painel de Histórico e Débitos do Usuário e Gestão de Usuários (`UsuarioController` — H3)
| Método | Rota | Perfis Permitidos | Descrição / Contrato |
|--------|------|-------------------|----------------------|
| `GET` | `/api/usuarios/me/historico-debitos` | `ALUNO`, `PROFESSOR` | **H3**: Retorna `PainelHistoricoDebitosDTO` contendo empréstimos ativos (com datas limite e renovações restantes), histórico paginado/recente de devoluções, lista de multas e `totalMultasPendentes`. |
| `POST` | `/api/usuarios` | `FUNCIONARIO`, `ADMIN` | Cadastra usuário (`UsuarioRequestDTO`) — `ROLE_FUNCIONARIO` pode cadastrar leitores acadêmicos; `ROLE_ADMIN` pode cadastrar qualquer perfil. |
| `GET` | `/api/usuarios` | `FUNCIONARIO`, `ADMIN` | Lista paginada (`size=20`) de usuários com filtros dinâmicos (`?nome=&matricula=&tipoUsuario=&statusConta=`). |

---

### 2.6 Multas (`MultaController` — H7)
| Método | Rota | Perfis Permitidos | Descrição / Contrato |
|--------|------|-------------------|----------------------|
| `GET` | `/api/multas/minhas` | `ALUNO`, `PROFESSOR` | **H3**: Lista paginada (`size=20`) das multas do usuário autenticado (`?statusPagamento=`). |
| `GET` | `/api/multas` | `FUNCIONARIO`, `ADMIN` | Lista paginada (`size=20`) de multas com filtros dinâmicos (`?matricula=&statusPagamento=`). |
| `PATCH` | `/api/multas/{idMulta}/baixar` | `FUNCIONARIO`, `ADMIN` | **H7**: Quita multa `PENDENTE`, atualizando `statusPagamento` para `PAGA` e registrando `dataPagamento` (`409` se já estiver `PAGA`). |

---

### 2.7 Sugestões de Aquisição (`SugestaoAquisicaoController` — H5)
| Método | Rota | Perfis Permitidos | Descrição / Contrato |
|--------|------|-------------------|----------------------|
| `POST` | `/api/sugestoes-aquisicao` | `PROFESSOR` | **H5**: Cria sugestão com `SugestaoAquisicaoRequestDTO(titulo, autor, editora, edicao, disciplina)` — salva obrigatoriamente com `status = PENDENTE` (`201 Created`). |
| `GET` | `/api/sugestoes-aquisicao` | `PROFESSOR`, `FUNCIONARIO`, `ADMIN` | Lista paginada (`size=20`) com filtros dinâmicos (`?disciplina=&status=`); `ROLE_PROFESSOR` visualiza suas próprias sugestões e equipe/admin visualiza todas. |

---

### 2.8 Parâmetros Globais e Relatórios (`ParametroController`, `RelatorioController` — H9, H10)
| Método | Rota | Perfis Permitidos | Descrição / Contrato |
|--------|------|-------------------|----------------------|
| `GET` | `/api/parametros` | `FUNCIONARIO`, `ADMIN` | **H9**: Consulta os parâmetros globais vigentes (`ParametroCirculacaoResponseDTO`). |
| `PUT` | `/api/parametros` | `ADMIN` | **H9**: Atualiza `taxaMultaDiaria`, prazos e limites por perfil (`ParametroCirculacaoRequestDTO` validado com `@Positive` / `@PositiveOrZero`). |
| `GET` | `/api/relatorios/circulacao` | `ADMIN` | **H10**: Gera relatório filtrado por `?dataInicio=YYYY-MM-DD&dataFim=YYYY-MM-DD&categoria=...&formato=PDF|CSV`. Retorna binário `application/pdf` ou `text/csv` com cabeçalho `Content-Disposition: attachment; filename="relatorio-circulacao.{pdf|csv}"` (`400` se intervalo de datas ou formato inválido). |
