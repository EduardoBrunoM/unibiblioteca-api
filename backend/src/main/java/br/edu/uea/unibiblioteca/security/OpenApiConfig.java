package br.edu.uea.unibiblioteca.security;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String ESQUEMA_BEARER_JWT = "bearerJwt";

    @Bean
    public OpenAPI unibibliotecaOpenApi() {
        SecurityScheme esquemaJwt = new SecurityScheme()
                .name(ESQUEMA_BEARER_JWT)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Informe o token JWT obtido em POST /api/auth/token");

        Info metadados = new Info()
                .title("UniBiblioteca API — UEA")
                .version("1.0.0")
                .description("Plataforma didática de gestão de biblioteca universitária em camadas.")
                .contact(new Contact().name("Equipe UniBiblioteca UEA").email("biblioteca@uea.edu.br"));

        return new OpenAPI()
                .info(metadados)
                .components(new Components().addSecuritySchemes(ESQUEMA_BEARER_JWT, esquemaJwt))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_BEARER_JWT));
    }
}
