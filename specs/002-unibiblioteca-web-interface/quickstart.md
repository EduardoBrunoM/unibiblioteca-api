# Quickstart & Integrated Validation Guide: UniBiblioteca Frontend + Backend

**Feature**: `002-unibiblioteca-web-interface`
**API Integration Contract**: [api-integration.md](./contracts/api-integration.md)
**UI Data Model**: [data-model.md](./data-model.md)

---

## 1. Pré-requisitos

- **Java 21 LTS** (para `/backend` via Maven Wrapper)
- **Node.js 22 LTS** e **npm 10+** (para `/frontend` Angular)
- **Docker Engine + Docker Compose v2** (para execução integrada dos 3 containers na Fase 5 e Fase 6)

---

## 2. Desenvolvimento Local (Backend `:8081` + Frontend `:4200` com Proxy)

### Terminal 1 — Subir a API Spring Boot (`dev` com H2 e usuários de teste)
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

### Terminal 2 — Subir o Frontend Angular (proxy `/api` → `http://localhost:8081`)
```powershell
cd frontend
npm install
npm start
```

- **Portal Web Angular**: `http://localhost:4200`
- **API Spring Boot / Swagger UI**: `http://localhost:8081/swagger-ui.html`

---

## 3. Roteiro de Validação Visual por Perfil (Contas `dev` / `prod` — senha `123456`)

1. **`ROLE_ALUNO` (`aluno@uea.edu.br`)**:
   - Autenticar na tela de Login (`01 · Login`), conferir redirecionamento para o Dashboard (`02 · Dashboard do aluno`), pesquisar no Catálogo (`03 · Catálogo de livros`), abrir Detalhes (`04 · Detalhes do livro`), verificar bloqueio de reserva em livro disponível e solicitar reserva em livro com `0` exemplares disponíveis (`UEA-SOM-001`). Acessar **Minha Conta** para renovar empréstimo (`+7 dias`) e consultar débitos.
2. **`ROLE_PROFESSOR` (`professor@uea.edu.br`)**:
   - Conferir prazo estendido (30 dias), acessar **Sugerir Aquisição**, testar validação de campos obrigatórios e submeter nova sugestão (`PENDENTE`).
3. **`ROLE_FUNCIONARIO` (`funcionario@uea.edu.br`)**:
   - Acessar **Balcão de Empréstimos**, registrar empréstimo físico (`20261001` + `UEA-ESM-001`), registrar devolução física, conferir exibição de multa em atraso e registrar baixa de quitação.
4. **`ROLE_ADMIN` (`admin@uea.edu.br`)**:
   - Acessar **Gestão do Acervo** (criar obra e exemplar), **Gestão de Usuários**, **Parametrização** (atualizar taxa de multa diária e prazos) e exportar relatório de circulação em PDF/CSV.

---

## 4. Execução Integrada com 3 Serviços no Docker Compose (Fases 5 e 6)

```powershell
# Na raiz do monorepositório (db + api + frontend Nginx)
docker compose up --build -d

# Verificar saúde dos 3 serviços
docker compose ps

# Encerrar ambiente
docker compose down
```

- **Frontend (Nginx)**: `http://localhost:4200` (servindo SPA Angular e fazendo proxy de `/api/**` para `api:8081`)
- **API Spring Boot (`prod`)**: `http://localhost:8081`
- **PostgreSQL 16 (`db`)**: porta `5432` com volume persistente `unibiblioteca_pgdata` e migrations Flyway `V1`/`V2`.
