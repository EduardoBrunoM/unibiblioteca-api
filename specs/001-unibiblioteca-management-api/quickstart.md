# Quickstart & Validation Guide: Plataforma UniBiblioteca API

**Feature**: `001-unibiblioteca-management-api`
**Contracts Reference**: [rest-api.md](./contracts/rest-api.md)
**Data Model Reference**: [data-model.md](./data-model.md)

---

## 1. Pré-requisitos

- **Java 21 LTS** (`java -version` >= 21)
- **Maven Wrapper** incluído no repositório (`./mvnw` no Linux/macOS ou `.\mvnw.cmd` no Windows)
- **Docker Engine + Docker Compose v2** (necessário para validação do perfil `prod` na Fase 6)
- **Insomnia** ou navegador para **Swagger UI** (para validação interativa na Fase 5)

---

## 2. Execução em Desenvolvimento (`dev` — H2 + Dados Fictícios)

O perfil `dev` é o padrão em `application.properties`, utilizando banco H2 em memória e carga automática de dados fictícios para os quatro perfis (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN`):

```powershell
# Compilar e executar a suíte de testes automatizados
.\mvnw.cmd clean test

# Subir a API no perfil dev (porta padrão 8080)
.\mvnw.cmd spring-boot:run
```

**Endpoints de inspeção em `dev`**:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`
- **H2 Console**: `http://localhost:8080/h2-console` (`JDBC URL: jdbc:h2:mem:unibiblioteca`)

---

## 3. Roteiro de Validação Ponta a Ponta (H1 a H10)

Após a conclusão das fases correspondentes, valide os cenários abaixo via Swagger UI ou importando `docs/insomnia-collection.json` no Insomnia (detalhes dos payloads em [rest-api.md](./contracts/rest-api.md)):

1. **Autenticação JWT ( Perfis )**:
   - Autenticar em `POST /api/auth/login` com cada conta fictícia (`aluno@uea.edu.br`, `professor@uea.edu.br`, `funcionario@uea.edu.br`, `admin@uea.edu.br`) e confirmar emissão do Bearer Token.
2. **H1 — Pesquisa Dinâmica e Reserva (`ROLE_ALUNO`)**:
   - Consultar `GET /api/obras?titulo=...&categoria=...` verificando paginação padrão `size=20` e contagem de exemplares disponíveis.
   - Tentar reservar obra com exemplar disponível (`POST /api/reservas`) → esperado `409 Conflict`.
   - Reservar obra com `0` exemplares disponíveis e aluno sem multas → esperado `201 Created` com `posicaoFila = 1`.
3. **H6 e H4 — Empréstimo no Balcão e Prazo Docente (`ROLE_FUNCIONARIO`)**:
   - Registrar empréstimo em `POST /api/emprestimos/balcao` para aluno (prazo padrão 14 dias) e para professor (prazo 30 dias, permitindo até 5 obras e bloqueando a 6ª com `409 Conflict`).
4. **H2 — Renovação Online (`ROLE_ALUNO`)**:
   - Renovar empréstimo ativo em `PATCH /api/emprestimos/{id}/renovar` (+7 dias corridos por vez) e verificar bloqueio `409 Conflict` acima de 3 renovações ou quando existir reserva ativa de terceiro.
5. **H7 e H3 — Devolução em Atraso, Multa Automática, Histórico e Baixa (`ROLE_FUNCIONARIO` / `ROLE_ALUNO`)**:
   - Devolver empréstimo vencido em `PATCH /api/emprestimos/{id}/devolver` → validar cálculo automático da multa (`dias × taxaDiaria`).
   - Consultar `GET /api/usuarios/me/historico-debitos` como aluno → verificar empréstimos, datas limite e multa `PENDENTE`.
   - Quitar multa em `PATCH /api/multas/{id}/baixar` como funcionário → confirmar mudança para `PAGA` e desbloqueio do aluno.
6. **H5 — Sugestão de Aquisição (`ROLE_PROFESSOR`)**:
   - Enviar sugestão em `POST /api/sugestoes-aquisicao` → confirmar criação com status `PENDENTE`.
7. **H8 — Notificação Diária de Atrasos > 24h (`ROLE_FUNCIONARIO`)**:
   - Acionar `POST /api/emprestimos/notificar-atrasos` → confirmar envio único no dia apenas para empréstimos vencidos há mais de 24 horas.
8. **H9 e H10 — Parametrização e Relatórios PDF/CSV (`ROLE_ADMIN`)**:
   - Atualizar taxa diária e prazos em `PUT /api/parametros`.
   - Baixar relatórios em `GET /api/relatorios/circulacao?dataInicio=...&dataFim=...&formato=PDF` e `formato=CSV` validando os arquivos gerados.

---

## 4. Execução em Produção (`prod` — Docker Compose + PostgreSQL + Flyway)

```powershell
# Construir imagem e iniciar PostgreSQL + UniBiblioteca API no perfil prod
docker compose up --build -d

# Verificar logs (Flyway aplicando migrações + Hibernate ddl-auto=validate)
docker compose logs -f unibiblioteca-api

# Encerrar containers ao finalizar os testes
docker compose down
```

**Resultado esperado em `prod`**:
- O container `postgres` sobe saudável (`healthcheck`), o Flyway aplica as migrações SQL versionadas, o Hibernate valida integralmente o esquema (`ddl-auto=validate`) sem erros e a API responde em `http://localhost:8080`.
