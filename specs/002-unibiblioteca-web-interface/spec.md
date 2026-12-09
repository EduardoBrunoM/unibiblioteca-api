# Feature Specification: Interface Gráfica Web UniBiblioteca — Portal Acadêmico e Operacional

**Feature Branch**: `002-unibiblioteca-web-interface`

**Created**: 2026-12-08

**Status**: Draft

**Input**: User description: "Especifique a interface gráfica para o sistema UniBiblioteca (Gestão de Biblioteca Universitária), referenciando o protótipo no Figma (https://www.figma.com/design/WMRzFawOIKHkleeezuCe4d/UniBiblioteca-%E2%80%93-Interface-e-Prot%C3%B3tipo?node-id=0-1&t=aWhiXqs8erJXUun4-1), contemplando as funcionalidades por perfil ROLE_ALUNO, ROLE_PROFESSOR, ROLE_FUNCIONARIO e ROLE_ADMIN, validação de formulários, estados de carregamento, tratamento de erros e bloqueio visual de ações não permitidas."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Acesso Autenticado e Navegação Adaptada por Perfil (Priority: P1)

Um usuário da comunidade universitária acessa a tela de entrada do portal UniBiblioteca, informa suas credenciais institucionais (e-mail ou matrícula e senha) e é direcionado automaticamente para o ambiente correspondente ao seu perfil (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO` ou `ROLE_ADMIN`), visualizando apenas os menus e ações compatíveis com suas permissões.

**Why this priority**: É a porta de entrada obrigatória para todas as operações autenticadas e garante desde o primeiro acesso o isolamento visual entre perfis acadêmicos, atendimento de balcão e administração.

**Independent Test**: Pode ser testada realizando login com uma conta de cada um dos quatro perfis, confirmando a exibição exclusiva dos menus permitidos, o bloqueio de navegação direta para telas restritas a outros perfis e a exibição de erro claro ao informar senha incorreta.

**Acceptance Scenarios**:

1. **Given** um visitante não autenticado na tela de login, **When** preenche e-mail/matrícula e senha válidos e confirma o acesso, **Then** a interface exibe indicador de carregamento durante a verificação, inicia a sessão autenticada e redireciona o usuário para a tela inicial do seu perfil exibindo seu nome e papel institucional no cabeçalho.
2. **Given** um formulário de login com campos obrigatórios vazios ou formato inválido, **When** o usuário tenta submeter ou sai do campo sem preenchê-lo, **Then** a interface destaca visualmente os campos pendentes e mantém o botão de envio bloqueado até o preenchimento válido.
3. **Given** credenciais incorretas informadas na tela de login, **When** o usuário submete o formulário, **Then** a interface exibe mensagem clara de falha de autenticação sem limpar indevidamente o identificador digitado e sem iniciar sessão.
4. **Given** um usuário autenticado com perfil `ROLE_ALUNO`, **When** tenta acessar diretamente pelo endereço do navegador uma tela exclusiva de `ROLE_FUNCIONARIO` ou `ROLE_ADMIN`, **Then** a interface impede a abertura da tela restrita, informa falta de permissão e redireciona o usuário para sua área autorizada.

---

### User Story 2 - Consulta Paginada ao Acervo e Solicitação de Reserva sem Estoque (Priority: P1)

Um leitor (`ROLE_ALUNO` ou `ROLE_PROFESSOR`) navega pelo catálogo de obras da biblioteca utilizando busca paginada e filtros por título, autor e categoria, visualizando em tempo real a disponibilidade de exemplares e podendo solicitar reserva diretamente na listagem ou no detalhe da obra apenas quando o livro estiver sem estoque disponível (`0` exemplares disponíveis).

**Why this priority**: Representa a principal entrega de autoatendimento acadêmico, conectando a descoberta visual do acervo à regra crítica de reserva condicionada à indisponibilidade de exemplares.

**Independent Test**: Pode ser testada filtrando obras por título, autor e categoria, navegando entre páginas de resultados, verificando que obras com exemplares disponíveis exibem o botão de reserva bloqueado/oculto e confirmando o registro de reserva com posição na fila para uma obra com estoque zero.

**Acceptance Scenarios**:

1. **Given** o catálogo de obras aberto, **When** o leitor informa filtros de título, autor e/ou categoria e aciona a pesquisa, **Then** a interface apresenta indicador de carregamento e atualiza a grade/lista paginada exibindo título, autor, editora, categoria e selo visual com a quantidade de exemplares disponíveis e totais.
2. **Given** uma obra listada com `1` ou mais exemplares disponíveis, **When** o leitor visualiza o cartão ou detalhe da obra, **Then** a ação de **Solicitar Reserva** aparece visualmente desabilitada (com orientação indicando disponibilidade imediata no balcão).
3. **Given** uma obra com `0` exemplares disponíveis e um aluno ou professor autenticado sem multas pendentes, **When** aciona **Solicitar Reserva**, **Then** a interface bloqueia cliques repetidos durante o envio, confirma o ingresso na fila e exibe a posição atribuída.
4. **Given** um leitor que possui multa pendente ou já detém reserva/empréstimo ativo da obra, **When** tenta solicitar reserva de uma obra sem estoque, **Then** a interface apresenta alerta explicativo detalhando o conflito de regra que impediu a reserva.

---

### User Story 3 - Módulo de Balcão Presencial: Empréstimos, Devoluções e Baixa de Multas (Priority: P1)

Um atendente da biblioteca (`ROLE_FUNCIONARIO`) opera o módulo de balcão presencial para registrar rapidamente empréstimos físicos informando matrícula do leitor e etiqueta do exemplar, registrar devoluções físicas com visualização imediata de eventual multa gerada por atraso e efetuar a baixa de quitação de multas pendentes.

**Why this priority**: Viabiliza todo o fluxo operacional presencial da biblioteca universitária com feedback imediato para o funcionário e o leitor no balcão.

**Independent Test**: Pode ser testada autenticando-se como `ROLE_FUNCIONARIO`, realizando um empréstimo físico por matrícula e etiqueta, registrando uma devolução (verificando a exibição de multa quando houver atraso) e efetuando a baixa de uma multa pendente até sua mudança visual para paga.

**Acceptance Scenarios**:

1. **Given** o funcionário autenticado no módulo de balcão, **When** preenche matrícula válida de usuário apto e etiqueta de exemplar disponível e confirma o empréstimo, **Then** a interface exibe o comprovante visual com nome do leitor, obra, etiqueta e data prevista de devolução calculada conforme o perfil (14 dias para aluno, 30 dias para professor).
2. **Given** uma tentativa de empréstimo no balcão para exemplar indisponível, etiqueta inexistente ou usuário bloqueado/com débito pendente, **When** o funcionário submete o formulário, **Then** a interface exibe alerta destacado informando exatamente o motivo da recusa (não encontrado ou conflito de regra).
3. **Given** um empréstimo ativo ou em atraso listado ou localizado por etiqueta no módulo de devolução, **When** o funcionário confirma a devolução física, **Then** a interface atualiza o status para concluído e, caso haja atraso, destaca imediatamente o valor da multa gerada.
4. **Given** a tela de gestão de multas exibindo débitos com status `PENDENTE`, **When** o funcionário aciona **Registrar Baixa / Quitação** em uma multa pendente, **Then** a interface atualiza o registro para `PAGA`, desabilita o botão de nova baixa naquele item e exibe confirmação de sucesso.

---

### User Story 4 - Painel "Minha Conta", Renovação Online e Extrato de Débitos (Priority: P2)

Um aluno (`ROLE_ALUNO`) ou professor (`ROLE_PROFESSOR`) acessa o painel **"Minha Conta"** para acompanhar seus empréstimos ativos com datas limite, renovar empréstimos online (`+7` dias corridos), consultar seu histórico de devoluções, gerenciar reservas ativas e conferir multas acumuladas ou pendentes.

**Why this priority**: Oferece transparência sobre prazos e situação financeira do leitor e permite renovar livros sem deslocamento ao balcão presencial.

**Independent Test**: Pode ser testada acessando "Minha Conta" com um leitor que possua empréstimos ativos e multas, executando uma renovação online válida (observando o acréscimo de 7 dias e atualização do contador) e verificando o bloqueio visual da renovação ao atingir 3 renovações ou em caso de atraso/débito.

**Acceptance Scenarios**:

1. **Given** um leitor autenticado acessando **"Minha Conta"**, **When** os dados são carregados, **Then** a interface apresenta de forma organizada seus empréstimos em aberto (com data prevista e renovações efetuadas de `3`), reservas na fila, histórico de empréstimos encerrados e resumo financeiro com o valor total de multas pendentes.
2. **Given** um empréstimo ativo dentro do prazo, com menos de 3 renovações e usuário sem multas pendentes, **When** o leitor clica em **Renovar (+7 dias)**, **Then** a interface exibe estado de processamento no botão, atualiza a nova data prevista de devolução e incrementa o contador de renovações na tela.
3. **Given** um empréstimo que já atingiu `3` renovações consecutivas, está vencido ou pertence a leitor com multa pendente, **When** o painel **"Minha Conta"** é exibido, **Then** o botão **Renovar** permanece visualmente bloqueado com legenda explicando o impedimento.
4. **Given** um empréstimo cuja obra passou a ter reserva ativa de outro leitor, **When** o titular tenta renovar online, **Then** a interface exibe mensagem clara informando que a renovação não é permitida devido à reserva de outro usuário na fila.

---

### User Story 5 - Área Docente e Formulário de Sugestão de Aquisição de Obras (Priority: P2)

Um docente (`ROLE_PROFESSOR`) utiliza todas as funcionalidades acadêmicas de consulta, reserva, renovação e "Minha Conta" (visualizando seus limites estendidos de 30 dias e até 5 obras) e acessa o formulário exclusivo de **Sugestão de Aquisição** para indicar novos livros para suas disciplinas.

**Why this priority**: Atende ao fluxo específico do corpo docente previsto no protótipo para evolução contínua do acervo bibliográfico dos cursos.

**Independent Test**: Pode ser testada autenticando-se como `ROLE_PROFESSOR`, validando a exibição da opção "Sugerir Aquisição" (invisível para alunos), testando as validações obrigatórias do formulário e enviando uma sugestão completa com retorno de status `PENDENTE`.

**Acceptance Scenarios**:

1. **Given** um professor autenticado na tela de **Sugestão de Aquisição**, **When** preenche Título, Autor, Editora, Edição e Disciplina e envia o formulário, **Then** a interface confirma o cadastro, limpa o formulário e exibe a nova indicação na lista de acompanhamento com status `PENDENTE`.
2. **Given** o formulário de sugestão com qualquer um dos cinco campos obrigatórios em branco, **When** o professor tenta enviar, **Then** a interface impede a submissão e sinaliza individualmente cada campo obrigatório não preenchido.

---

### User Story 6 - Administração Mestre: Acervo, Usuários, Parâmetros e Relatórios (Priority: P3)

Um administrador (`ROLE_ADMIN`) gerencia de forma centralizada o cadastro mestre de obras e exemplares, o cadastro e consulta de usuários, a parametrização global de taxas de multa e prazos/limites por perfil, e a emissão de relatórios de circulação por período e categoria.

**Why this priority**: Consolida na interface gráfica a governança institucional completa sobre catálogo, contas de acesso e regras operacionais da biblioteca.

**Independent Test**: Pode ser testada autenticando-se como `ROLE_ADMIN`, cadastrando uma nova obra e um exemplar físico, cadastrando um novo usuário, alterando a taxa diária na tela de parâmetros e baixando um relatório filtrado por período.

**Acceptance Scenarios**:

1. **Given** um administrador autenticado na gestão mestre do acervo, **When** cadastra ou edita uma obra com dados bibliográficos válidos e adiciona exemplares por código de etiqueta, **Then** os novos itens passam imediatamente a constar nas listagens do acervo com validação contra duplicidade de ISBN ou etiqueta.
2. **Given** um administrador na tela de gestão de usuários, **When** cadastra um novo usuário com nome, e-mail válido, matrícula, senha inicial, perfil e status da conta, **Then** o registro é confirmado na listagem paginada de usuários.
3. **Given** um administrador na tela de **Parametrização**, **When** altera a taxa de multa diária ou os prazos e limites de aluno/professor com valores numéricos válidos e salva, **Then** a interface exibe os parâmetros vigentes atualizados e bloqueia qualquer tentativa de salvar valores negativos ou inválidos.
4. **Given** um administrador na seção de relatórios (quando acionada), **When** seleciona data inicial, data final válida e formato PDF ou CSV, **Then** a interface inicia o download do arquivo gerado ou informa erro de validação caso a data final seja anterior à inicial.

---

### Edge Cases

- **Sessão expirada durante o uso (`401`)**: Se a sessão expirar enquanto o usuário estiver preenchendo uma tela ou acionando um botão, a interface deve encerrar o estado local com segurança, exibir aviso amigável de sessão expirada e redirecionar para a tela de login.
- **Cliques múltiplos em ações transacionais**: Botões de confirmação (empréstimo, devolução, renovação, reserva, baixa de multa e cadastros) devem ficar desabilitados enquanto a operação estiver em andamento para impedir envios duplicados.
- **Busca sem resultados**: Quando filtros de obras, exemplares, empréstimos, reservas, multas ou usuários não retornarem registros, a interface deve exibir um estado vazio claro (*empty state*) com opção rápida para limpar os filtros, nunca uma tabela quebrada.
- **Erros detalhados de validação do servidor (`400`)**: Caso uma validação retorne múltiplos campos inválidos, a interface deve apresentar as mensagens correspondentes de forma legível ao usuário.
- **Recurso inexistente (`404`) e Conflito de negócio (`409`)**: Matrículas ou etiquetas digitadas incorretamente no balcão (`404`) devem ser diferenciadas visualmente de bloqueios de regra de negócio (`409`, como multa pendente, estoque esgotado/disponível ou limite atingido), orientando a próxima ação correta.
- **Visitante não autenticado no catálogo público**: Caso o portal permita consulta pública ao catálogo antes do login, botões de ação individual como **Reservar** devem permanecer bloqueados ou orientar o visitante a autenticar-se.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: A interface DEVE disponibilizar tela de autenticação por identificador (e-mail ou matrícula) e senha, mantendo a sessão do usuário autenticado e permitindo encerramento explícito de sessão (*logout*).
- **FR-002**: A interface DEVE adaptar menus de navegação, painéis iniciais e guardas de rota conforme o perfil autenticado (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN`), ocultando ou bloqueando visualmente funcionalidades não permitidas ao perfil.
- **FR-003**: A interface DEVE seguir a identidade visual, hierarquia de informação e organização de telas definidas no protótipo de referência do UniBiblioteca no Figma, mantendo layout responsivo para desktop e dispositivos menores.
- **FR-004**: A interface DEVE apresentar tela de consulta ao acervo com paginação (padrão de 20 itens por página) e filtros combináveis por título, autor e categoria (além de ISBN), exibindo o total de exemplares e o quantitativo disponível de cada obra.
- **FR-005**: A interface DEVE habilitar a solicitação de reserva para `ROLE_ALUNO` e `ROLE_PROFESSOR` somente em obras com `0` exemplares disponíveis, bloqueando visualmente a ação quando houver exemplar disponível em estoque ou quando o leitor estiver visivelmente impedido no seu painel.
- **FR-006**: A interface DEVE disponibilizar o painel **"Minha Conta"** para `ROLE_ALUNO` e `ROLE_PROFESSOR`, consolidando empréstimos ativos (com datas limite e contagem de renovações), reservas do leitor, histórico de devoluções e extrato de multas/débitos com totalizador pendente.
- **FR-007**: No painel **"Minha Conta"**, a interface DEVE permitir a renovação online (`+7` dias) de empréstimos ativos elegíveis e bloquear visualmente o botão de renovação quando o empréstimo já tiver atingido `3` renovações, estiver vencido ou o leitor possuir multa pendente.
- **FR-008**: A interface DEVE disponibilizar para `ROLE_PROFESSOR` o formulário de **Sugestão de Aquisição de Obras** (Título, Autor, Editora, Edição e Disciplina) e a visualização das sugestões enviadas com seu respectivo status.
- **FR-009**: A interface DEVE disponibilizar para `ROLE_FUNCIONARIO` o **Módulo de Balcão Presencial**, contemplando registro de empréstimo físico (matrícula e código de etiqueta), registro de devolução física (por listagem ou leitura de etiqueta) com exibição imediata de multa apurada em atraso, consulta/baixa de quitação de multas pendentes e acionamento operacional de notificação de atrasos.
- **FR-010**: A interface DEVE disponibilizar para `ROLE_ADMIN` os módulos de **Gestão Mestre do Acervo** (cadastro/edição de obras e cadastro/listagem de exemplares — acessível também a `ROLE_FUNCIONARIO` onde autorizado pela política de acervo), **Gestão de Usuários** (listagem filtrada e cadastro de contas) e **Parametrização Institucional** (edição de taxa diária de multa, prazos e limites por perfil), além da exportação de relatórios de circulação (PDF e CSV).
- **FR-011**: Todos os formulários da interface DEVEM validar campos obrigatórios, formatos (como e-mail e intervalos de datas) e limites numéricos positivos antes do envio, exibindo mensagens de erro junto aos campos e bloqueando o envio inválido.
- **FR-012**: Todas as consultas paginadas e ações de escrita DEVEM exibir estados visuais explícitos de carregamento (*loading*) e desabilitar o reenvio concorrente enquanto aguarda resposta.
- **FR-013**: A interface DEVE tratar e apresentar de forma padronizada e compreensível todas as categorias de falha de comunicação e negócio: dados inválidos (`400`, listando campos rejeitados quando aplicável), sessão ausente ou expirada (`401`, limpando a sessão e direcionando ao login), permissão insuficiente (`403`), registro não encontrado (`404`) e conflito de regra de negócio (`409`, exibindo a mensagem exata do motivo do bloqueio), além de indisponibilidade de rede.

### Key Entities

- **Sessão do Usuário Autenticado**: Representa o estado ativo do usuário no portal (identificador, nome, perfil institucional `ROLE_*`, indicador de validade da sessão e permissões visuais derivadas).
- **Visão de Catálogo (Obra e Exemplares)**: Representa os dados bibliográficos exibidos nas buscas paginadas, quantitativos de disponibilidade (`total` vs. `disponíveis`) e lista de cópias físicas por etiqueta e status.
- **Painel "Minha Conta"**: Agregado visual do leitor reunindo empréstimos em andamento (prazos de 14 ou 30 dias, renovações restantes), fila de reservas, histórico de devoluções e extrato de multas pendentes/pagas.
- **Operação de Balcão (Empréstimo, Devolução e Multa)**: Representa os registros operacionais manipulados pelo funcionário no atendimento presencial, incluindo comprovante de retirada, resumo de devolução e quitação financeira.
- **Sugestão Docente e Parâmetros Globais**: Representam, respectivamente, as indicações bibliográficas submetidas por professores (`PENDENTE`) e os indicadores globais de multa diária, prazos e limites geridos pela administração.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Usuários de qualquer um dos quatro perfis autenticam-se e alcançam sua funcionalidade principal (pesquisa de obra, "Minha Conta", empréstimo no balcão ou parametrização) em até 3 cliques após o login.
- **SC-002**: 100% das ações não permitidas ao perfil logado ou visivelmente inelegíveis pelo estado exibido na tela (como reservar livro com exemplar disponível, renovar pela 4ª vez ou baixar multa já paga) encontram-se ocultas ou visualmente bloqueadas antes mesmo do clique.
- **SC-003**: 100% dos formulários impedem submissão com campos obrigatórios vazios ou valores inválidos, apresentando orientação imediata de correção sem necessidade de recarregar a página.
- **SC-004**: 100% das respostas de erro (`400`, `401`, `403`, `404` e `409`) são traduzidas em notificações ou alertas legíveis em português na interface, sem expor telas em branco, travamentos de botão em carregamento infinito ou mensagens técnicas brutas.
- **SC-005**: Funcionários registram um empréstimo físico ou uma devolução com conferência/baixa de multa pelo módulo de balcão em menos de 30 segundos na interface gráfica.

## Assumptions

- **Serviço de backend ativo**: A interface gráfica consome os contratos e regras de negócio já estabelecidos no serviço da plataforma UniBiblioteca (`http://localhost:8081/api` em ambiente local), sem duplicar cálculos financeiros definitivos fora da fonte oficial de dados.
- **Fidelidade visual ao protótipo Figma**: A paleta institucional, tipografia, disposição de cartões/tabelas e componentes visuais seguem a referência do protótipo no Figma informado na especificação, adaptando-se de forma consistente às quatro visões de perfil.
- **Acesso público opcional ao catálogo**: Caso o visitante acesse o catálogo antes de entrar com sua conta, a pesquisa de obras permanece consultável, mas qualquer ação transacional (como reservar) exige sessão autenticada com perfil autorizado.
