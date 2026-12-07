# Research & Technical Decisions: Plataforma UniBiblioteca API

**Feature**: `001-unibiblioteca-management-api`
**Date**: 2026-12-06

## 1. Stack Base: Java 21 + Spring Boot 4.1.2 + Maven Wrapper

- **Decision**: Adotar **Java 21 LTS**, **Maven Wrapper (`./mvnw`)** e **Spring Boot `4.1.2`** (baseado em Spring Framework 7 e Jakarta EE 11), utilizando os starters modulares do Spring Boot 4 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-security`, `spring-boot-starter-oauth2-resource-server`, `spring-boot-starter-flyway`, `spring-boot-h2console` e `spring-boot-starter-mail`).
- **Rationale**: Atende integralmente à especificação técnica solicitada. No Spring Boot 4.x, os starters foram modularizados (`spring-boot-starter-webmvc` em substituição ao antigo `spring-boot-starter-web`, `spring-boot-h2console` explícito para console H2 em `dev` e `spring-boot-starter-flyway` + `flyway-database-postgresql` para migrações em `prod`), evitando falhas de autoconfiguração.
- **Alternatives considered**:
  - *Spring Boot 3.x*: descartado porque o requisito exige explicitamente Spring Boot `4.1.2` e `springdoc` `3.2.0`.
  - *Gradle*: descartado em favor do Maven Wrapper (`mvnw`), mais didático e explicitamente solicitado.

## 2. Documentação Interativa e Coleção de Testes: springdoc 3.2.0 + Insomnia

- **Decision**: Utilizar `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.0` configurado exclusivamente via `.properties` com esquema de segurança `Bearer JWT`, acompanhado de coleção exportada para **Insomnia** (`docs/insomnia-collection.json`) na Fase 5.
- **Rationale**: A linha `3.x` do `springdoc-openapi` é a versão compatível com Spring Boot 4 / Spring Framework 7. A combinação de Swagger UI (`/swagger-ui.html`) e coleção Insomnia permite demonstração imediata em aula de todos os fluxos H1–H10 e dos quatro perfis (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN`).
- **Alternatives considered**:
  - *Springfox / springdoc 2.x*: incompatíveis com Spring Boot 4.x.

## 3. Autenticação Stateless e RBAC: OAuth2 Resource Server + Nimbus JOSE (JWT)

- **Decision**: Implementar segurança stateless na camada `br.edu.uea.unibiblioteca.security` usando **Spring Security** + **OAuth2 Resource Server (`oauth2-jose`)** com `JwtEncoder` e `JwtDecoder` (par de chaves RSA ou chave simétrica HMAC-SHA256 via Nimbus JOSE) e endpoint local `/api/auth/login` que autentica credenciais do `Usuario` (`BCryptPasswordEncoder`) e emite JWT contendo a claim de autoridades (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_FUNCIONARIO`, `ROLE_ADMIN`).
- **Rationale**: Usa nativamente os componentes oficiais `spring-boot-starter-oauth2-resource-server` e `spring-security-oauth2-jose` sem exigir infraestrutura externa complexa (como Keycloak) para execução didática em `dev` ou no `docker-compose.yml` de `prod`, mantendo compatibilidade padrão OAuth2 Bearer Token.
- **Alternatives considered**:
  - *Identity Provider externo obrigatório (Keycloak/Auth0)*: aumentaria drasticamente o peso do ambiente didático e dificultaria testes locais isolados.
  - *Filtro JWT manual com biblioteca terceira (`jjwt`)*: desnecessário quando `oauth2-resource-server` / `oauth2-jose` já fornece `NimbusJwtEncoder` e `NimbusJwtDecoder` nativos e padronizados.

## 4. Persistência, Perfis (`dev` vs. `prod`) e Migrações

- **Decision**:
  - **Perfil `dev`** (`application-dev.properties`): Banco H2 em memória (`jdbc:h2:mem:unibiblioteca`), console H2 habilitado, Flyway desabilitado (`spring.flyway.enabled=false`), `spring.jpa.hibernate.ddl-auto=create-drop` e inicializador de dados fictícios (`@Profile("dev")`) populando usuários dos 4 perfis, obras, exemplares, empréstimos, reservas, multas e parâmetros iniciais.
  - **Perfil `prod`** (`application-prod.properties`): PostgreSQL 16/17 gerenciado via Docker Compose, Flyway habilitado (`spring.flyway.enabled=true`) com scripts versionados em `src/main/resources/db/migration/` e `spring.jpa.hibernate.ddl-auto=validate`.
  - **Configuração**: 100% em arquivos `.properties` (`application.properties`, `application-dev.properties`, `application-prod.properties`, `application-test.properties`), zero arquivos YAML do Spring.
- **Rationale**: Cumpre rigorosamente a Constituição (`v1.1.0`) e os requisitos do plano: agilidade zero-config para estudantes no perfil `dev` e governança estrita de banco relacional em `prod` (`Flyway` + `validate`).
- **Alternatives considered**:
  - *Flyway ativo também no H2*: pode introduzir divergências sutis de dialeto DDL entre H2 e PostgreSQL; manter `create-drop` + seeder Java em `dev` e `Flyway` + `validate` no PostgreSQL em `prod` é mais limpo e previsível.

## 5. Modelagem JPA, Tipos Java e Entidades de Apoio (H5 e H9)

- **Decision**:
  - Modelar fielmente as 6 entidades centrais do Diagrama de Classes (`Usuario`, `Obra`, `Exemplar`, `Emprestimo`, `Reserva`, `Multa`) em `br.edu.uea.unibiblioteca.model`, adotando tipos modernos equivalentes no ecossistema Java 21 / JPA: `LocalDate` / `LocalDateTime` para datas de negócio e `BigDecimal` (`precision = 10, scale = 2`) para valores monetários (`Multa.valor` e taxa diária), evitando erros de arredondamento de ponto flutuante.
  - Incluir duas entidades auxiliares enxutas em `model` para persistir os requisitos funcionais explícitos de H5 e H9 sem estado volátil em memória: `SugestaoAquisicao` (H5) e `ParametroCirculacao` (H9).
  - Aplicar **Lombok seletivo** (`@Getter`, `@Setter`, `@NoArgsConstructor` nas entidades JPA, nunca `@Data`, e `equals`/`hashCode` baseados apenas no identificador quando necessário).
- **Rationale**: Garante fidelidade ao modelo de domínio da especificação, precisão financeira em multas e persistência completa de H1 a H10 tanto em H2 quanto em PostgreSQL.
- **Alternatives considered**:
  - *`java.util.Date` e `Double` literais no JPA*: `java.util.Date` é legado/mutável e `Double` gera imprecisões em cálculos monetários (`dias × taxa`).
  - *Guardar parâmetros H9 ou sugestões H5 em memória*: perderia dados a cada reinício em produção e violaria a natureza stateless da API.

## 6. Filtros Dinâmicos, Paginação, Mapeamentos e Tratamento de Erros

- **Decision**:
  - **Filtros dinâmicos**: `JpaSpecificationExecutor<T>` com classes utilitárias de `Specification` na camada `repository` (ex.: `ObraSpecification` filtrando opcionalmente por `titulo`, `autor`, `isbn`, `categoria` com `LIKE` case-insensitive; `EmprestimoSpecification` filtrando por período, categoria, status e usuário).
  - **Paginação no banco**: uso de `Pageable` com `@PageableDefault(size = 20)` e `spring.data.web.pageable.default-page-size=20` em `application.properties`, retornando DTO paginado em `record` (`PaginaResponseDTO<T>`) para manter contratos estáveis e limpos no OpenAPI.
  - **Mapeamento DTO ↔ Entidade**: mapeamento direto e explícito em métodos dedicados na camada `service` (ou fábricas estáticas nos `record`s de resposta para leitura simples, sem lógica de negócio), sem bibliotecas de reflexão/geração como MapStruct ou ModelMapper.
  - **Tratamento de erros HTTP**: `@RestControllerAdvice` traduzindo exceções para `400 Bad Request` (validação de entrada/parâmetros), `404 Not Found` (recurso inexistente) e `409 Conflict` (violação de regra de negócio/estado como exemplar indisponível, multa pendente, limite excedido ou reserva concorrente), além de `401`/`403` tratados pelo Resource Server/Spring Security.
- **Rationale**: Mantém o código 100% transparente para fins didáticos, executa filtros e paginação diretamente no SQL gerado pelo JPA e padroniza as respostas de erro exigidas.
- **Alternatives considered**:
  - *MapStruct*: adiciona processamento extra de anotações ao lado do Lombok e oculta o mapeamento didático.
  - *Paginação em memória (`List.subList`)*: ineficiente e contraria o requisito de paginação no banco.

## 7. Rotina de Notificação (H8) e Exportação de Relatórios PDF/CSV (H10)

- **Decision**:
  - **H8 (Notificações de atraso > 24h)**: Agendamento diário via `@Scheduled(cron = ...)` na camada `service` aliado a endpoint administrativo/operacional (`POST /api/emprestimos/notificar-atrasos` restrito a `ROLE_FUNCIONARIO`/`ROLE_ADMIN`) para verificação imediata em aula/Insomnia. Envio via `JavaMailSender` (com fallback/log estruturado seguro em `dev` caso nenhum servidor SMTP local esteja rodando) e controle de `ultimaNotificacaoAtraso` no `Emprestimo` para impedir duplicidade no mesmo dia.
  - **H10 (Relatórios PDF e CSV)**: Geração na camada `service` usando `OpenPDF` (`com.github.librepdf:openpdf`) para `application/pdf` e formatação CSV UTF-8 nativa para `text/csv`, ambos consultando os dados filtrados por período e categoria no banco.
- **Rationale**: Permite testar H8 tanto automaticamente quanto sob demanda no Insomnia, e entrega relatórios reais em PDF e CSV com dependências leves e compatíveis com Java 21.
- **Alternatives considered**:
  - *JasperReports para PDF*: excessivamente pesado e complexo para um projeto didático em camadas.
