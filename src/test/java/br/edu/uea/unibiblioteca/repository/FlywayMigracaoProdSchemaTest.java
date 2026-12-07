package br.edu.uea.unibiblioteca.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:flywayprodcheck;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=true",
        "spring.flyway.locations=classpath:db/migration",
        "spring.jpa.hibernate.ddl-auto=validate",
        "unibiblioteca.seed.enabled=false"
})
class FlywayMigracaoProdSchemaTest {

    private final MockMvc mockMvc;
    private final int portaConfigurada;

    @Autowired
    FlywayMigracaoProdSchemaTest(
            MockMvc mockMvc,
            @Value("${server.port}") int portaConfigurada
    ) {
        this.mockMvc = mockMvc;
        this.portaConfigurada = portaConfigurada;
    }

    @Test
    @DisplayName("Deve validar server.port=8081, migrations Flyway V1/V2 com ddl-auto=validate e login dos dados iniciais")
    void deveValidarFlywayComDdlAutoValidateECargaInicial() throws Exception {
        assertThat(portaConfigurada).isEqualTo(8081);

        mockMvc.perform(get("/api/obras"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(greaterThanOrEqualTo(3))));

        mockMvc.perform(post("/api/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "admin@uea.edu.br",
                                  "senha": "123456"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil").value("ROLE_ADMIN"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }
}
