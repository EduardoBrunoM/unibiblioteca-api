# Feature Specification: Plataforma UniBiblioteca — Gestão de Biblioteca Universitária

**Feature Branch**: `001-unibiblioteca-management-api`

**Created**: 2026-12-06

**Status**: Draft

**Input**: User description: "Crie a API RESTful para a plataforma UniBiblioteca (Sistema de Gestão de Biblioteca Universitária) conforme a arquitetura em camadas e o modelo de domínio em docs/model-diagram.png, contemplando os perfis ROLE_ALUNO, ROLE_PROFESSOR, ROLE_FUNCIONARIO e ROLE_ADMIN, as histórias de usuário H1 a H10 e o diagrama de classes de domínio."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - H6: Registrar Empréstimo no Balcão (Priority: P1)

Um funcionário da biblioteca (`ROLE_FUNCIONARIO`) registra presencialmente o empréstimo físico de um exemplar a um usuário acadêmico informando a matrícula do usuário e o código de etiqueta do exemplar, garantindo que apenas exemplares disponíveis sejam emprestados a usuários aptos e sem débitos pendentes.

**Why this priority**: É a operação central de circulação física da biblioteca; sem o registro de empréstimos não existem devoluções, renovações, multas ou histórico de circulação.

**Independent Test**: Pode ser testada integralmente autenticando-se como `ROLE_FUNCIONARIO`, registrando um empréstimo para um usuário sem multas e um exemplar disponível, e validando tanto a criação do empréstimo com data prevista calculada quanto o bloqueio para exemplar indisponível ou usuário inadimplente.

**Acceptance Scenarios**:

1. **Given** um usuário com `statusConta` ativo, sem multas pendentes e abaixo do limite de empréstimos do seu perfil, e um exemplar com status `DISPONIVEL`, **When** o funcionário (`ROLE_FUNCIONARIO`) registra o empréstimo informando a `matricula` e o `codigoEtiqueta`, **Then** o sistema cria o empréstimo com status `ATIVO`, define `qtdRenovacoes` igual a `0`, calcula a `dataDevolucaoPrevista` conforme o perfil do usuário e altera o status do exemplar para `EMPRESTADO`.
2. **Given** um exemplar com status diferente de `DISPONIVEL` (como `EMPRESTADO`, `RESERVADO` para outro usuário ou `INDISPONIVEL`), **When** o funcionário tenta registrar o empréstimo para essa etiqueta, **Then** o sistema bloqueia a operação e informa que o exemplar não está disponível para empréstimo.
3. **Given** um usuário que possui pelo menos uma multa com `statusPagamento` igual a `PENDENTE` ou conta bloqueada/inativa, **When** o funcionário tenta registrar um novo empréstimo para essa matrícula, **Then** o sistema rejeita a operação informando a existência de débito ou restrição cadastral.

---

### User Story 2 - H7: Registrar Devolução e Baixa de Multa (Priority: P1)

Um funcionário da biblioteca (`ROLE_FUNCIONARIO`) registra a devolução física de um exemplar emprestado; caso haja atraso em relação à data prevista, o sistema calcula automaticamente os dias corridos em atraso, gera a multa correspondente (`dias × taxa diária`) e permite registrar a quitação dessa multa no atendimento.

**Why this priority**: Fecha o ciclo essencial de circulação do acervo, recompondo a disponibilidade dos exemplares e aplicando a governança financeira sobre atrasos.

**Independent Test**: Pode ser testada registrando a devolução de um empréstimo no prazo (sem multa) e de um empréstimo vencido (gerando multa automática), seguida pela operação de baixa/pagamento da multa gerada.

**Acceptance Scenarios**:

1. **Given** um empréstimo `ATIVO` cuja `dataDevolucaoPrevista` é igual ou posterior à data atual e sem reservas ativas para a obra, **When** o funcionário (`ROLE_FUNCIONARIO`) registra a devolução do exemplar, **Then** o sistema preenche a `dataDevolucaoEfetiva`, encerra o empréstimo como `CONCLUIDO`, retorna o exemplar para `DISPONIVEL` e não gera multa.
2. **Given** um empréstimo vencido há `N` dias corridos (`N >= 1`) e uma taxa diária vigente configurada, **When** o funcionário registra a devolução do exemplar, **Then** o sistema conclui o empréstimo, calcula automaticamente o atraso de `N` dias e gera uma `Multa` vinculada ao empréstimo com `valor = N × taxa diária` e `statusPagamento` igual a `PENDENTE`.
3. **Given** uma `Multa` registrada com `statusPagamento` igual a `PENDENTE`, **When** o funcionário registra a baixa/quitação dessa multa, **Then** o sistema atualiza o `statusPagamento` para `PAGA` e libera o usuário de restrição financeira caso não possua outras multas pendentes.

---

### User Story 3 - H1: Pesquisar e Reservar Livro (Priority: P1)

Um aluno (`ROLE_ALUNO`) pesquisa obras no acervo utilizando filtros por título, autor, ISBN e categoria para verificar disponibilidade e solicita reserva na fila de espera quando todos os exemplares da obra estiverem indisponíveis e o aluno não possuir multas pendentes.

**Why this priority**: Garante a descoberta autônoma do acervo pelos estudantes e organiza de forma justa a demanda por obras esgotadas no momento.

**Independent Test**: Pode ser testada pesquisando obras com combinações de filtros (título, autor, ISBN, categoria), tentando reservar uma obra com exemplar disponível (deve negar) e reservando uma obra com `0` exemplares disponíveis com um aluno adimplente (deve aprovar e atribuir posição na fila).

**Acceptance Scenarios**:

1. **Given** obras cadastradas no acervo com seus respectivos exemplares, **When** o aluno (`ROLE_ALUNO`) pesquisa informando título, autor, ISBN e/ou categoria, **Then** o sistema retorna as obras correspondentes exibindo os dados bibliográficos e o quantitativo de exemplares disponíveis.
2. **Given** uma obra com `0` exemplares disponíveis e um aluno com conta ativa, sem multas pendentes e sem reserva ativa para essa mesma obra, **When** o aluno solicita a reserva da obra, **Then** o sistema registra a `Reserva` com status `ATIVA` e atribui sequencialmente a próxima `posicaoFila`.
3. **Given** uma obra que possui `1` ou mais exemplares disponíveis, **When** o aluno tenta solicitar reserva para essa obra, **Then** o sistema recusa a reserva informando que há exemplares disponíveis para empréstimo imediato.
4. **Given** um aluno que possui multa com `statusPagamento` igual a `PENDENTE`, **When** o aluno tenta reservar uma obra com `0` exemplares disponíveis, **Then** o sistema bloqueia a reserva informando a existência de débito pendente.

---

### User Story 4 - H4: Empréstimo com Prazo Expandido para Professor (Priority: P2)

Um professor (`ROLE_PROFESSOR`) realiza empréstimos usufruindo de condições acadêmicas diferenciadas, com prazo base de 30 dias corridos e limite de até 5 obras emprestadas simultaneamente.

**Why this priority**: Atende diretamente às necessidades didáticas e de pesquisa docente, diferenciando regras de circulação por perfil acadêmico.

**Independent Test**: Pode ser testada registrando empréstimos para um usuário `ROLE_PROFESSOR`, verificando o prazo previsto de 30 dias corridos, permitindo até 5 empréstimos ativos e bloqueando a tentativa de um 6º empréstimo simultâneo.

**Acceptance Scenarios**:

1. **Given** um usuário com perfil `ROLE_PROFESSOR`, sem multas pendentes e com menos de 5 empréstimos ativos, **When** um empréstimo é registrado para esse professor, **Then** o sistema define a `dataDevolucaoPrevista` para 30 dias corridos a partir da `dataEmprestimo` (ou conforme parâmetro vigente do perfil docente).
2. **Given** um professor que já possui 5 empréstimos ativos simultâneos, **When** tenta-se registrar um 6º empréstimo antes da devolução de algum exemplar, **Then** o sistema bloqueia a operação informando que o limite máximo de 5 obras simultâneas do perfil professor foi atingido.

---

### User Story 5 - H2: Renovar Empréstimo Online (Priority: P2)

Um aluno (`ROLE_ALUNO`) renova online seus empréstimos ativos de forma autônoma, prorrogando a devolução em +7 dias corridos por renovação até o limite de 3 renovações consecutivas, desde que não exista reserva ativa de outro usuário para a obra.

**Why this priority**: Reduz filas no balcão presencial e oferece conveniência aos estudantes sem prejudicar outros leitores na fila de reserva.

**Independent Test**: Pode ser testada realizando até 3 renovações consecutivas em um empréstimo ativo sem reservas concorrentes (somando +7 dias a cada vez) e validando o bloqueio na 4ª tentativa ou quando houver reserva ativa de outro usuário.

**Acceptance Scenarios**:

1. **Given** um empréstimo `ATIVO` pertencente ao aluno autenticado, dentro do prazo de devolução, com `qtdRenovacoes < 3`, sem multas pendentes do aluno e sem reserva `ATIVA` de outro usuário para a obra, **When** o aluno solicita a renovação online, **Then** o sistema incrementa `qtdRenovacoes` em `1` e estende a `dataDevolucaoPrevista` em mais 7 dias corridos.
2. **Given** um empréstimo `ATIVO` cuja obra possui reserva `ATIVA` registrada por outro usuário, **When** o aluno tenta renovar o empréstimo online, **Then** o sistema nega a renovação informando que a obra está reservada para outro leitor.
3. **Given** um empréstimo `ATIVO` que já atingiu `qtdRenovacoes = 3`, **When** o aluno solicita nova renovação, **Then** o sistema bloqueia a operação informando que o limite máximo de 3 renovações consecutivas foi atingido.

---

### User Story 6 - H3: Consultar Histórico e Débitos (Priority: P2)

Um aluno (`ROLE_ALUNO`) consulta sua situação individual na biblioteca, visualizando seus empréstimos ativos com datas limite de devolução, histórico de empréstimos concluídos e relação de multas acumuladas e pendentes.

**Why this priority**: Proporciona transparência financeira e controle de prazos ao estudante, prevenindo atrasos e facilitando a regularização de pendências.

**Independent Test**: Pode ser testada autenticando-se como `ROLE_ALUNO` com empréstimos ativos, concluídos e multas registradas, verificando a exibição fiel das datas limite, quantidades de renovações e valores pendentes/pagos, sem acesso a dados de terceiros.

**Acceptance Scenarios**:

1. **Given** um aluno autenticado que possui empréstimos ativos, devolvidos e multas associadas, **When** consulta seu painel de histórico e débitos, **Then** o sistema apresenta seus empréstimos ativos com `dataDevolucaoPrevista`, o histórico de devoluções anteriores, a lista individualizada de multas e o saldo total de multas pendentes.
2. **Given** um aluno autenticado sem empréstimos ou multas registradas, **When** consulta seu histórico e débitos, **Then** o sistema retorna listas vazias e saldo devedor igual a zero sem erros.

---

### User Story 7 - H9: Configurar Parâmetros Globais (Priority: P2)

Um administrador (`ROLE_ADMIN`) parametriza globalmente a taxa de multa diária e os prazos e limites de circulação por perfil de usuário, permitindo adaptar as regras operacionais da biblioteca sem intervenção técnica no sistema.

**Why this priority**: Viabiliza a governança institucional sobre valores de multas e políticas de prazo ao longo dos períodos letivos.

**Independent Test**: Pode ser testada alterando a taxa diária de multa e o prazo de empréstimo de um perfil como `ROLE_ADMIN` e confirmando que novos empréstimos e novas devoluções em atraso passam a aplicar imediatamente os valores atualizados.

**Acceptance Scenarios**:

1. **Given** um usuário autenticado com perfil `ROLE_ADMIN`, **When** atualiza a taxa de multa diária e os prazos/limites de empréstimo por perfil com valores positivos válidos, **Then** o sistema salva os novos parâmetros globais e passa a aplicá-los aos próximos empréstimos e cálculos de multa.
2. **Given** uma tentativa de configurar taxa de multa negativa ou prazo de empréstimo igual ou menor que zero, **When** o administrador envia a alteração, **Then** o sistema rejeita a atualização informando os limites válidos aceitos.
3. **Given** um usuário sem perfil `ROLE_ADMIN`, **When** tenta alterar os parâmetros globais de circulação, **Then** o sistema nega o acesso à operação.

---

### User Story 8 - H5: Sugerir Aquisição de Livros (Priority: P3)

Um professor (`ROLE_PROFESSOR`) envia sugestões de aquisição bibliográfica informando Título, Autor, Editora, Edição e Disciplina vinculada, registrando a demanda para avaliação futura do acervo com status inicial `PENDENTE`.

**Why this priority**: Apoia a atualização contínua da bibliografia básica e complementar dos cursos universitários a partir da indicação direta do corpo docente.

**Independent Test**: Pode ser testada autenticando-se como `ROLE_PROFESSOR`, submetendo o formulário completo de sugestão e verificando que o registro é salvo com status `PENDENTE` e vinculado ao professor solicitante.

**Acceptance Scenarios**:

1. **Given** um professor autenticado (`ROLE_PROFESSOR`), **When** submete uma sugestão de aquisição preenchida com Título, Autor, Editora, Edição e Disciplina, **Then** o sistema registra a sugestão com status inicial `PENDENTE` e data de solicitação atual.
2. **Given** uma sugestão de aquisição com qualquer campo obrigatório ausente (Título, Autor, Editora, Edição ou Disciplina), **When** o professor envia o formulário, **Then** o sistema rejeita o registro apontando os campos obrigatórios faltantes.

---

### User Story 9 - H8: Notificar Empréstimos Atrasados (Priority: P3)

Uma rotina diária automatizada (também passível de acionamento/verificação operacional por `ROLE_FUNCIONARIO`) identifica todos os empréstimos ativos vencidos há mais de 24 horas e envia notificação por e-mail aos usuários responsáveis alertando sobre o atraso.

**Why this priority**: Estimula a devolução rápida de exemplares retidos, aumentando a rotatividade do acervo para toda a comunidade acadêmica.

**Independent Test**: Pode ser testada preparando empréstimos vencidos há mais de 24 horas e empréstimos vencidos há menos de 24 horas, executando a rotina de notificação e validando que apenas os vencidos há mais de 24 horas geram envio de e-mail sem duplicidade no mesmo dia.

**Acceptance Scenarios**:

1. **Given** empréstimos não devolvidos cuja `dataDevolucaoPrevista` expirou há mais de 24 horas, **When** a rotina diária de notificação é executada, **Then** o sistema envia notificação por e-mail para cada usuário em atraso contendo os dados da obra, exemplar e data prevista vencida, marcando o empréstimo como `ATRASADO`.
2. **Given** um empréstimo vencido há menos de 24 horas ou que já recebeu notificação de atraso na data atual, **When** a rotina de notificação é executada novamente no mesmo dia, **Then** o sistema ignora esse empréstimo para evitar notificações prematuras ou duplicadas.

---

### User Story 10 - H10: Gerar Relatórios de Circulação (Priority: P3)

Um administrador (`ROLE_ADMIN`) gera relatórios gerenciais de circulação do acervo filtrando por período (data inicial e final) e categoria da obra, exportando os resultados nos formatos PDF e CSV.

**Why this priority**: Fornece indicadores consolidados de uso do acervo por área do conhecimento para apoiar auditorias, compras e decisões administrativas.

**Independent Test**: Pode ser testada autenticando-se como `ROLE_ADMIN`, solicitando a exportação de um relatório filtrado por período e categoria tanto em PDF quanto em CSV, e verificando a integridade dos dados exportados.

**Acceptance Scenarios**:

1. **Given** movimentações de empréstimo e devolução registradas em diferentes datas e categorias, **When** o administrador (`ROLE_ADMIN`) solicita o relatório de circulação informando período válido e categoria (ou todas as categorias) com formato `PDF` ou `CSV`, **Then** o sistema gera e entrega o arquivo correspondente contendo os registros e totalizadores do filtro selecionado.
2. **Given** um filtro de período em que a data final é anterior à data inicial, **When** o administrador solicita a geração do relatório, **Then** o sistema rejeita a solicitação informando inconsistência no intervalo de datas.

---

### Edge Cases

- **Reserva com exemplar disponível**: Se ao menos 1 exemplar da obra estiver `DISPONIVEL`, qualquer pedido de reserva deve ser recusado orientando o usuário a retirar o livro diretamente.
- **Reserva duplicada pelo mesmo usuário**: Um usuário não pode manter duas reservas `ATIVA` simultâneas para a mesma `Obra`, nem reservar uma `Obra` da qual já possua exemplar atualmente emprestado.
- **Devolução de obra com fila de reserva**: Quando um exemplar devolvido pertence a uma `Obra` com reservas `ATIVA`, o exemplar passa a atender prioritariamente o primeiro usuário da fila (`posicaoFila = 1`), reordenando as demais posições quando atendida ou cancelada.
- **Renovação de empréstimo já atrasado**: Empréstimos cuja `dataDevolucaoPrevista` já foi ultrapassada não podem ser renovados online; o usuário deve devolver o exemplar presencialmente no balcão.
- **Devolução sem atraso (data limite exata)**: Devoluções realizadas até o fim do dia da `dataDevolucaoPrevista` resultam em `0` dias de atraso e não geram registro de `Multa`.
- **Mudança de parâmetros com empréstimos em curso**: Alterações de prazos por `ROLE_ADMIN` aplicam-se a novos empréstimos realizados a partir da mudança, preservando a `dataDevolucaoPrevista` já firmada nos empréstimos anteriormente abertos.
- **Relatório sem movimentações no filtro**: Caso não existam empréstimos no período e categoria filtrados, o relatório PDF ou CSV ainda deve ser gerado validamente com cabeçalho e indicação explícita de zero ocorrências.
- **Acesso cruzado entre perfis**: Usuários autenticados não podem consultar histórico/débitos de outros usuários (exceto equipe autorizada de atendimento/administração) nem executar ações exclusivas de perfis superiores.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: O sistema DEVE autenticar usuários e impor controle de acesso baseado nos quatro perfis institucionais: `ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO` e `ROLE_ADMIN`.
- **FR-002**: O sistema DEVE impedir novos empréstimos, reservas e renovações para usuários cujo `statusConta` não esteja ativo ou que possuam qualquer `Multa` com `statusPagamento` igual a `PENDENTE`.
- **FR-003**: O sistema DEVE permitir a consulta ao catálogo de obras com filtros combináveis e opcionais por título, autor, ISBN e categoria, informando o total de exemplares e a quantidade atualmente disponível (H1).
- **FR-004**: O sistema DEVE permitir que usuários acadêmicos autorizados (`ROLE_ALUNO` e `ROLE_PROFESSOR`) solicitem reserva de uma `Obra` exclusivamente quando ela possuir `0` exemplares com status `DISPONIVEL`, atribuindo `posicaoFila` sequencial por ordem cronológica de solicitação (H1).
- **FR-005**: O sistema DEVE impedir que um usuário mantenha mais de uma reserva `ATIVA` para a mesma `Obra` ou reserve uma `Obra` da qual já detenha empréstimo ativo.
- **FR-006**: O sistema DEVE permitir que `ROLE_ALUNO` (e `ROLE_PROFESSOR`, respeitadas as mesmas regras de fila) renove online um empréstimo `ATIVO` e dentro do prazo, acrescendo `+7` dias corridos à `dataDevolucaoPrevista` por renovação até o máximo de `3` renovações consecutivas (`qtdRenovacoes <= 3`), desde que não exista reserva `ATIVA` de outro usuário para a mesma `Obra` (H2).
- **FR-007**: O sistema DEVE permitir que o usuário consulte seus próprios empréstimos ativos, datas limite (`dataDevolucaoPrevista`), histórico de empréstimos encerrados e multas vinculadas (valores, datas de geração e status de pagamento), incluindo o total pendente acumulado (H3).
- **FR-008**: O sistema DEVE aplicar ao perfil `ROLE_PROFESSOR` prazo base padrão de `30` dias corridos por empréstimo e limite máximo padrão de `5` obras emprestadas simultaneamente (H4).
- **FR-009**: O sistema DEVE aplicar ao perfil `ROLE_ALUNO` prazo base e limite de empréstimos simultâneos próprios do perfil discente (parametrizáveis pelo administrador, assumindo inicialmente 14 dias corridos e até 3 obras simultâneas).
- **FR-010**: O sistema DEVE permitir que `ROLE_PROFESSOR` cadastre sugestões de aquisição de livros contendo obrigatoriamente Título, Autor, Editora, Edição e Disciplina, registrando-as automaticamente com status inicial `PENDENTE` (H5).
- **FR-011**: O sistema DEVE permitir que `ROLE_FUNCIONARIO` registre empréstimos presenciais no balcão a partir da `matricula` do usuário e do `codigoEtiqueta` do exemplar, validando disponibilidade do exemplar, regularidade da conta, ausência de multas pendentes e respeito ao limite de empréstimos simultâneos do perfil (H6).
- **FR-012**: O sistema DEVE permitir que `ROLE_FUNCIONARIO` registre a devolução de um exemplar emprestado, gravando a `dataDevolucaoEfetiva`, atualizando o status do empréstimo para `CONCLUIDO` e ajustando o status do exemplar para `DISPONIVEL` (ou reservado ao primeiro da fila quando houver reserva `ATIVA` para a obra) (H7).
- **FR-013**: Ao registrar devolução após a `dataDevolucaoPrevista`, o sistema DEVE calcular automaticamente os dias corridos de atraso e gerar uma `Multa` vinculada ao empréstimo com valor igual a `diasEmAtraso × taxaMultaDiaria` e `statusPagamento` igual a `PENDENTE` (H7).
- **FR-014**: O sistema DEVE permitir que `ROLE_FUNCIONARIO` efetue a baixa/quitação de multas pendentes, alterando `statusPagamento` para `PAGA` (H7).
- **FR-015**: O sistema DEVE executar uma rotina diária (e disponibilizar acionamento operacional autorizado para `ROLE_FUNCIONARIO`) que identifique empréstimos não devolvidos vencidos há mais de 24 horas, atualize sua situação de atraso quando aplicável e envie notificação por e-mail aos usuários responsáveis sem duplicidade no mesmo dia (H8).
- **FR-016**: O sistema DEVE permitir que `ROLE_ADMIN` consulte e atualize globalmente a taxa de multa diária e os prazos/limites de circulação por perfil de usuário, validando valores estritamente positivos (H9).
- **FR-017**: O sistema DEVE permitir que `ROLE_ADMIN` gere relatórios de circulação filtrados por intervalo de datas e categoria de obra, com exportação nos formatos `PDF` e `CSV` (H10).
- **FR-018**: O sistema DEVE prover operações administrativas/operacionais de cadastro e consulta de usuários, obras e exemplares para `ROLE_FUNCIONARIO` e `ROLE_ADMIN`, de modo que todo o ciclo de acervo e circulação funcione de forma autossuficiente.

### Key Entities

- **Usuario**: Representa qualquer pessoa vinculada à plataforma (`idUsuario`, `nome`, `email`, `matricula` única, `tipoUsuario` [`ALUNO`, `PROFESSOR`, `FUNCIONARIO`, `ADMIN`] e `statusConta` [`ATIVA`, `BLOQUEADA`, `INATIVA`]). Pode realizar múltiplos empréstimos e solicitar múltiplas reservas.
- **Obra**: Representa o título bibliográfico catalogado (`idObra`, `titulo`, `autor`, `isbn` único, `editora`, `categoria`). Possui um ou mais exemplares físicos (`1..*`) e pode ser alvo de reservas (`0..*`).
- **Exemplar**: Representa a cópia física individualizada de uma obra (`idExemplar`, `codigoEtiqueta` único, `status` [`DISPONIVEL`, `EMPRESTADO`, `RESERVADO`, `INDISPONIVEL`]). Pertence a exatamente uma `Obra` e vincula-se ao histórico de empréstimos.
- **Emprestimo**: Representa a cessão temporária de um exemplar a um usuário (`idEmprestimo`, `dataEmprestimo`, `dataDevolucaoPrevista`, `dataDevolucaoEfetiva`, `qtdRenovacoes`, `status` [`ATIVO`, `ATRASADO`, `CONCLUIDO`]). Pode gerar no máximo uma `Multa` (`0..1`).
- **Reserva**: Representa a inscrição de um usuário na fila de espera por uma obra sem exemplares disponíveis (`idReserva`, `dataReserva`, `posicaoFila`, `status` [`ATIVA`, `ATENDIDA`, `CANCELADA`, `EXPIRADA`]).
- **Multa**: Representa a penalidade financeira gerada por atraso na devolução (`idMulta`, `valor`, `dataGeracao`, `statusPagamento` [`PENDENTE`, `PAGA`]), associada ao empréstimo correspondente.
- **SugestaoAquisicao**: Representa a indicação bibliográfica enviada por um professor (`titulo`, `autor`, `editora`, `edicao`, `disciplina`, `dataSolicitacao`, `status` inicial `PENDENTE`, associada ao `Usuario` docente).
- **ParametroSistema**: Representa a configuração institucional vigente de circulação gerida pelo administrador (taxa de multa diária, prazos base de empréstimo e limites simultâneos por perfil, além do prazo e limite de renovações).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Usuários consultam o catálogo por título, autor, ISBN ou categoria e obtêm a lista de obras com disponibilidade atualizada em até 2 segundos em 95% das pesquisas.
- **SC-002**: 100% das tentativas de empréstimo, reserva ou renovação que violem regras de negócio (exemplar indisponível, usuário com multa pendente, limite simultâneo excedido, mais de 3 renovações ou obra com reserva de terceiro) são impedidas imediatamente com indicação clara do motivo da recusa.
- **SC-003**: Funcionários concluem o registro de empréstimo ou devolução no balcão (incluindo geração e baixa de multa quando aplicável) em menos de 30 segundos por operação.
- **SC-004**: 100% das devoluções efetuadas após a data prevista geram multa com cálculo exato (`dias corridos em atraso × taxa diária vigente`).
- **SC-005**: 100% dos empréstimos em aberto vencidos há mais de 24 horas são processados pela rotina diária e resultam em um único envio de notificação de atraso por dia para cada empréstimo elegível.
- **SC-006**: Administradores exportam relatórios de circulação por período e categoria nos formatos PDF e CSV em até 10 segundos para volumes de até 50.000 registros de empréstimo.

## Assumptions

- **Valores iniciais padrão para `ROLE_ALUNO` e multa diária**: Enquanto o administrador (`ROLE_ADMIN`) não alterar os parâmetros via H9, o sistema adota valores iniciais institucionais padrão de `14` dias corridos de prazo base e limite de `3` obras simultâneas para `ROLE_ALUNO`, `30` dias corridos e `5` obras simultâneas para `ROLE_PROFESSOR` (conforme H4), `+7` dias por renovação até `3` renovações (conforme H2) e taxa inicial de multa diária de `R$ 2,00`.
- **Contagem de prazos e atrasos**: Todos os prazos de empréstimo, renovação e cálculo de multa são contabilizados em dias corridos; o atraso para fins de multa corresponde à diferença positiva em dias entre a data efetiva da devolução e a data prevista de devolução.
- **Escopo do pagamento de multas**: A quitação de multa em H7 consiste no registro operacional de baixa/recebimento pelo funcionário no balcão, sem integração obrigatória com gateways bancários externos nesta versão.
- **Gestão básica de cadastros**: Para viabilizar as operações de circulação (H1 a H10), funcionários e administradores dispõem de operações básicas de manutenção de obras, exemplares e usuários respeitando os respectivos níveis de permissão.
