# Data Model: Plataforma UniBiblioteca API

**Feature**: `001-unibiblioteca-management-api`
**Package**: `br.edu.uea.unibiblioteca.model`
**Date**: 2026-12-06

> **Diretriz de Lombok Seletivo**: Todas as entidades JPA utilizam `@Getter`, `@Setter` e `@NoArgsConstructor` (com construtores de conveniência quando útil), **nunca** `@Data`. Relacionamentos `@ManyToOne` e `@OneToOne` usam `FetchType.LAZY` por padrão para evitar *N+1 queries* e ciclos de serialização, sendo projetados explicitamente em DTOs `record` na camada `service`.

---

## 1. Enumerações de Domínio (`br.edu.uea.unibiblioteca.model`)

| Enum | Valores | Descrição |
|------|---------|-----------|
| `TipoUsuario` | `ALUNO`, `PROFESSOR`, `FUNCIONARIO`, `ADMIN` | Mapeado para autoridades Spring Security `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN`. |
| `StatusConta` | `ATIVA`, `BLOQUEADA`, `INATIVA` | Apenas contas `ATIVA` podem autenticar e realizar operações acadêmicas/circulação. |
| `StatusExemplar` | `DISPONIVEL`, `EMPRESTADO`, `RESERVADO`, `INDISPONIVEL` | Estado físico/operacional de cada cópia catalogada. |
| `StatusEmprestimo` | `ATIVO`, `ATRASADO`, `CONCLUIDO` | Ciclo de vida do empréstimo. |
| `StatusReserva` | `ATIVA`, `ATENDIDA`, `CANCELADA`, `EXPIRADA` | Ciclo de vida da solicitação na fila de reserva da obra. |
| `StatusPagamento` | `PENDENTE`, `PAGA` | Situação financeira da multa gerada por atraso. |
| `StatusSugestao` | `PENDENTE`, `APROVADA`, `REJEITADA` | Estado da sugestão de aquisição enviada pelo professor (inicia sempre em `PENDENTE`). |

---

## 2. Entidades Principais do Modelo de Domínio (Diagrama de Classes)

### 2.1 `Usuario` (tabela `usuarios`)
| Campo | Tipo Java | Coluna / Restrições | Regra / Observação |
|-------|-----------|---------------------|--------------------|
| `idUsuario` | `Long` | `id_usuario` PK, `IDENTITY` | Identificador único. |
| `nome` | `String` | `nome` `VARCHAR(150) NOT NULL` | Nome completo. |
| `email` | `String` | `email` `VARCHAR(150) NOT NULL UNIQUE` | E-mail institucional (usado no login e notificações H8). |
| `matricula` | `String` | `matricula` `VARCHAR(30) NOT NULL UNIQUE` | Matrícula funcional/acadêmica lida no balcão (H6). |
| `senhaHash` | `String` | `senha_hash` `VARCHAR(255) NOT NULL` | Hash BCrypt para autenticação JWT (nunca exposto em DTO). |
| `tipoUsuario` | `TipoUsuario` | `tipo_usuario` `VARCHAR(20) NOT NULL` (`STRING`) | Define perfil RBAC e regras de prazo/limite. |
| `statusConta` | `StatusConta` | `status_conta` `VARCHAR(20) NOT NULL` (`STRING`) | Bloqueia empréstimos/reservas quando diferente de `ATIVA`. |

**Relacionamentos**:
- `1 Usuario` → `0..* Reserva` (`mappedBy = "usuario"`)
- `1 Usuario` → `0..* Emprestimo` (`mappedBy = "usuario"`)

---

### 2.2 `Obra` (tabela `obras`)
| Campo | Tipo Java | Coluna / Restrições | Regra / Observação |
|-------|-----------|---------------------|--------------------|
| `idObra` | `Long` | `id_obra` PK, `IDENTITY` | Identificador único. |
| `titulo` | `String` | `titulo` `VARCHAR(200) NOT NULL` | Indexado para busca textual (`Specification`). |
| `autor` | `String` | `autor` `VARCHAR(150) NOT NULL` | Indexado para busca por autor. |
| `isbn` | `String` | `isbn` `VARCHAR(20) NOT NULL UNIQUE` | ISBN único da obra. |
| `editora` | `String` | `editora` `VARCHAR(120) NOT NULL` | Editora da publicação. |
| `categoria` | `String` | `categoria` `VARCHAR(80) NOT NULL` | Usada em filtros de acervo (H1) e relatórios (H10). |

**Relacionamentos**:
- `1 Obra` → `1..* Exemplar` (`mappedBy = "obra"`)
- `1 Obra` ← `0..* Reserva` (`mappedBy = "obra"`)

---

### 2.3 `Exemplar` (tabela `exemplares`)
| Campo | Tipo Java | Coluna / Restrições | Regra / Observação |
|-------|-----------|---------------------|--------------------|
| `idExemplar` | `Long` | `id_exemplar` PK, `IDENTITY` | Identificador único. |
| `codigoEtiqueta` | `String` | `codigo_etiqueta` `VARCHAR(50) NOT NULL UNIQUE` | Etiqueta física lida no balcão (H6/H7). |
| `status` | `StatusExemplar` | `status` `VARCHAR(20) NOT NULL` (`STRING`) | Inicia em `DISPONIVEL`. |
| `obra` | `Obra` | `id_obra` FK `NOT NULL` | `@ManyToOne(fetch = LAZY)`. |

**Relacionamentos**:
- `N Exemplar` → `1 Obra`
- `1 Exemplar` → `0..* Emprestimo`

---

### 2.4 `Emprestimo` (tabela `emprestimos`)
| Campo | Tipo Java | Coluna / Restrições | Regra / Observação |
|-------|-----------|---------------------|--------------------|
| `idEmprestimo` | `Long` | `id_emprestimo` PK, `IDENTITY` | Identificador único. |
| `dataEmprestimo` | `LocalDateTime` | `data_emprestimo` `TIMESTAMP NOT NULL` | Instante de abertura do empréstimo. |
| `dataDevolucaoPrevista` | `LocalDateTime` | `data_devolucao_prevista` `TIMESTAMP NOT NULL` | Data/hora limite (usada no cálculo de dias em atraso H7 e janela >24h H8). |
| `dataDevolucaoEfetiva` | `LocalDateTime` | `data_devolucao_efetiva` `TIMESTAMP NULL` | Preenchida no ato da devolução (H7). |
| `qtdRenovacoes` | `Integer` | `qtd_renovacoes` `INTEGER NOT NULL DEFAULT 0` | Limite máximo de `3` renovações consecutivas (H2). |
| `status` | `StatusEmprestimo` | `status` `VARCHAR(20) NOT NULL` (`STRING`) | `ATIVO`, `ATRASADO` ou `CONCLUIDO`. |
| `dataUltimaNotificacaoAtraso` | `LocalDate` | `data_ultima_notificacao_atraso` `DATE NULL` | Controle idempotente diário para H8 (evita reenvio no mesmo dia). |
| `usuario` | `Usuario` | `id_usuario` FK `NOT NULL` | `@ManyToOne(fetch = LAZY)`. |
| `exemplar` | `Exemplar` | `id_exemplar` FK `NOT NULL` | `@ManyToOne(fetch = LAZY)`. |
| `multa` | `Multa` | `mappedBy = "emprestimo"` | `@OneToOne` opcional (`0..1`). |

---

### 2.5 `Reserva` (tabela `reservas`)
| Campo | Tipo Java | Coluna / Restrições | Regra / Observação |
|-------|-----------|---------------------|--------------------|
| `idReserva` | `Long` | `id_reserva` PK, `IDENTITY` | Identificador único. |
| `dataReserva` | `LocalDateTime` | `data_reserva` `TIMESTAMP NOT NULL` | Instante da solicitação. |
| `posicaoFila` | `Integer` | `posicao_fila` `INTEGER NOT NULL` | Ordem sequencial por `Obra` entre reservas `ATIVA`. |
| `status` | `StatusReserva` | `status` `VARCHAR(20) NOT NULL` (`STRING`) | `ATIVA`, `ATENDIDA`, `CANCELADA`, `EXPIRADA`. |
| `usuario` | `Usuario` | `id_usuario` FK `NOT NULL` | `@ManyToOne(fetch = LAZY)`. |
| `obra` | `Obra` | `id_obra` FK `NOT NULL` | `@ManyToOne(fetch = LAZY)`. |

---

### 2.6 `Multa` (tabela `multas`)
| Campo | Tipo Java | Coluna / Restrições | Regra / Observação |
|-------|-----------|---------------------|--------------------|
| `idMulta` | `Long` | `id_multa` PK, `IDENTITY` | Identificador único. |
| `valor` | `BigDecimal` | `valor` `NUMERIC(10,2) NOT NULL` | Calculado como `diasEmAtraso × taxaMultaDiaria` (`> 0`). |
| `dataGeracao` | `LocalDateTime` | `data_geracao` `TIMESTAMP NOT NULL` | Instante do registro da devolução em atraso. |
| `dataPagamento` | `LocalDateTime` | `data_pagamento` `TIMESTAMP NULL` | Preenchida na baixa pelo funcionário (H7). |
| `statusPagamento` | `StatusPagamento` | `status_pagamento` `VARCHAR(20) NOT NULL` (`STRING`) | Inicia em `PENDENTE`; muda para `PAGA` na quitação. |
| `emprestimo` | `Emprestimo` | `id_emprestimo` FK `NOT NULL UNIQUE` | `@OneToOne(fetch = LAZY)` garantindo cardinalidade `0..1` → `0..1`. |

---

## 3. Entidades Complementares de Persistência (Requisitos H5 e H9)

### 3.1 `SugestaoAquisicao` (tabela `sugestoes_aquisicao` — H5)
| Campo | Tipo Java | Coluna / Restrições | Regra / Observação |
|-------|-----------|---------------------|--------------------|
| `idSugestao` | `Long` | `id_sugestao` PK, `IDENTITY` | Identificador único. |
| `titulo` | `String` | `titulo` `VARCHAR(200) NOT NULL` | Título sugerido. |
| `autor` | `String` | `autor` `VARCHAR(150) NOT NULL` | Autor da obra sugerida. |
| `editora` | `String` | `editora` `VARCHAR(120) NOT NULL` | Editora. |
| `edicao` | `String` | `edicao` `VARCHAR(50) NOT NULL` | Edição indicada. |
| `disciplina` | `String` | `disciplina` `VARCHAR(120) NOT NULL` | Componente curricular atendido. |
| `status` | `StatusSugestao` | `status` `VARCHAR(20) NOT NULL` (`STRING`) | Sempre criado como `PENDENTE`. |
| `dataSugestao` | `LocalDateTime` | `data_sugestao` `TIMESTAMP NOT NULL` | Data/hora do envio. |
| `professor` | `Usuario` | `id_professor` FK `NOT NULL` | Usuário `ROLE_PROFESSOR` autor da sugestão. |

### 3.2 `ParametroCirculacao` (tabela `parametros_circulacao` — H9)
Registro único institucional (id fixo `1L` semeado via Flyway em `prod` e seeder em `dev`):
| Campo | Tipo Java | Coluna / Restrições | Valor Inicial Padrão |
|-------|-----------|---------------------|----------------------|
| `idParametro` | `Long` | `id_parametro` PK | `1` |
| `taxaMultaDiaria` | `BigDecimal` | `taxa_multa_diaria` `NUMERIC(10,2) NOT NULL` | `2.00` |
| `prazoDiasAluno` | `Integer` | `prazo_dias_aluno` `INTEGER NOT NULL` | `14` |
| `limiteObrasAluno` | `Integer` | `limite_obras_aluno` `INTEGER NOT NULL` | `3` |
| `prazoDiasProfessor` | `Integer` | `prazo_dias_professor` `INTEGER NOT NULL` | `30` (H4) |
| `limiteObrasProfessor` | `Integer` | `limite_obras_professor` `INTEGER NOT NULL` | `5` (H4) |
| `prazoRenovacaoDias` | `Integer` | `prazo_renovacao_dias` `INTEGER NOT NULL` | `7` (H2) |
| `limiteMaxRenovacoes` | `Integer` | `limite_max_renovacoes` `INTEGER NOT NULL` | `3` (H2) |
| `atualizadoEm` | `LocalDateTime` | `atualizado_em` `TIMESTAMP NOT NULL` | Data da última alteração administrativa. |

---

## 4. Transições de Estado e Regras Invariantes

1. **Exemplar**:
   - `DISPONIVEL` → `EMPRESTADO` (ao registrar empréstimo no balcão — H6).
   - `EMPRESTADO` → `DISPONIVEL` (ao devolver exemplar sem fila de reserva ativa na obra — H7).
   - `EMPRESTADO` → `RESERVADO` (ao devolver exemplar quando há reserva `ATIVA` na posição `1` para a obra, ou atendendo imediatamente a fila conforme fluxo de balcão — H1/H7).
   - `RESERVADO` → `EMPRESTADO` (quando o usuário contemplado na posição `1` retira o exemplar no balcão, mudando a `Reserva` para `ATENDIDA` e decrementando `posicaoFila` das demais reservas `ATIVA`).
2. **Empréstimo**:
   - Criado como `ATIVO` (`qtdRenovacoes = 0`).
   - Permanece `ATIVO` nas renovações online (`+7` dias em `dataDevolucaoPrevista`, `qtdRenovacoes + 1`, máximo `3`, bloqueado se houver `Reserva` `ATIVA` de terceiro ou se já estiver atrasado).
   - `ATIVO` → `ATRASADO` (quando identificado vencido há `> 24h` pela rotina H8).
   - `ATIVO` ou `ATRASADO` → `CONCLUIDO` (ao registrar devolução em H7; gera `Multa` `PENDENTE` se `ChronoUnit.DAYS.between(dataDevolucaoPrevista.toLocalDate(), dataDevolucaoEfetiva.toLocalDate()) > 0`).
3. **Multa**:
   - Criada como `PENDENTE` na devolução com atraso (`valor = diasAtraso * taxaMultaDiaria`).
   - `PENDENTE` → `PAGA` exclusivamente por operação de baixa realizada por `ROLE_FUNCIONARIO` (ou `ROLE_ADMIN`).
