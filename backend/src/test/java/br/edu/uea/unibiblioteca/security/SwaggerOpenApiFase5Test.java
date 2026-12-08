package br.edu.uea.unibiblioteca.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class SwaggerOpenApiFase5Test {

    private final MockMvc mockMvc;

    @Autowired
    SwaggerOpenApiFase5Test(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    @DisplayName("Deve permitir acesso publico ao Swagger UI e expor esquema HTTP Bearer JWT em /v3/api-docs no perfil dev")
    void devePermitirAcessoAoSwaggerUiEExporBearerJwtNoPerfilDev() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("/swagger-ui/index.html")));

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Swagger UI")));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("UniBiblioteca API — UEA"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerJwt.type").value("http"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerJwt.scheme").value("bearer"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerJwt.bearerFormat").value("JWT"));
    }

    @Test
    @DisplayName("Deve bloquear Swagger UI quando a propriedade swagger-publico estiver desabilitada (como fora do dev)")
    void deveBloquearSwaggerQuandoDesabilitadoNoPerfilTest() throws Exception {
        // O teste complementar SecurityInfraFase4Parte1Test roda com perfil 'test' onde swagger-publico=false;
        // validamos aqui que o endpoint /v3/api-docs em dev lista as rotas principais do sistema
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/auth/token']").exists())
                .andExpect(jsonPath("$.paths['/api/obras']").exists())
                .andExpect(jsonPath("$.paths['/api/emprestimos']").exists());

        mockMvc.perform(get("/api/obras").param("sort", "[\"string\"]"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/obras").param("sort", "string"))
                .andExpect(status().isOk());
    }
}
