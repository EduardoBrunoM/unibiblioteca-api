package br.edu.uea.unibiblioteca.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final String chaveSecretaJwt;
    private final boolean swaggerPublico;
    private final List<String> origensCorsPermitidas;
    private final JwtRolesConverter jwtRolesConverter;

    public SecurityConfig(
            @Value("${unibiblioteca.jwt.chave-secreta}") String chaveSecretaJwt,
            @Value("${unibiblioteca.security.swagger-publico:false}") boolean swaggerPublico,
            @Value("${unibiblioteca.cors.origens-permitidas:http://localhost:4200}") String origensCors,
            JwtRolesConverter jwtRolesConverter
    ) {
        this.chaveSecretaJwt = chaveSecretaJwt;
        this.swaggerPublico = swaggerPublico;
        this.origensCorsPermitidas = Arrays.stream(origensCors.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        this.jwtRolesConverter = jwtRolesConverter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtAuthenticationConverter conversorAuth = new JwtAuthenticationConverter();
        conversorAuth.setJwtGrantedAuthoritiesConverter(jwtRolesConverter);

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rotas -> {
                    if (swaggerPublico) {
                        rotas.requestMatchers(
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/webjars/**",
                                "/h2-console/**"
                        ).permitAll();
                    }
                    rotas
                            .requestMatchers(HttpMethod.POST, "/api/auth/token", "/api/auth/login").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/obras/**", "/api/exemplares/**").permitAll()
                            .requestMatchers(HttpMethod.POST, "/api/obras/**", "/api/exemplares/**")
                            .hasAnyRole("ADMIN", "FUNCIONARIO")
                            .requestMatchers(HttpMethod.PUT, "/api/obras/**", "/api/exemplares/**")
                            .hasAnyRole("ADMIN", "FUNCIONARIO")
                            .requestMatchers(HttpMethod.DELETE, "/api/obras/**", "/api/exemplares/**")
                            .hasAnyRole("ADMIN", "FUNCIONARIO")
                            .requestMatchers(HttpMethod.PATCH, "/api/emprestimos/*/renovar")
                            .hasAnyRole("ALUNO", "PROFESSOR")
                            .requestMatchers(
                                    HttpMethod.POST,
                                    "/api/emprestimos",
                                    "/api/emprestimos/balcao",
                                    "/api/emprestimos/devolucao-balcao",
                                    "/api/emprestimos/notificar-atrasos"
                            ).hasRole("FUNCIONARIO")
                            .requestMatchers(HttpMethod.PATCH, "/api/emprestimos/*/devolver").hasRole("FUNCIONARIO")
                            .requestMatchers(HttpMethod.PATCH, "/api/multas/*/baixar").hasRole("FUNCIONARIO")
                            .requestMatchers(HttpMethod.GET, "/api/emprestimos/**", "/api/multas/**")
                            .hasAnyRole("FUNCIONARIO", "ADMIN")
                            .requestMatchers(HttpMethod.POST, "/api/reservas").hasAnyRole("ALUNO", "PROFESSOR")
                            .requestMatchers("/api/reservas/**")
                            .hasAnyRole("ALUNO", "PROFESSOR", "FUNCIONARIO", "ADMIN")
                            .requestMatchers(HttpMethod.POST, "/api/sugestoes-aquisicao").hasRole("PROFESSOR")
                            .requestMatchers(HttpMethod.GET, "/api/sugestoes-aquisicao/**")
                            .hasAnyRole("PROFESSOR", "FUNCIONARIO", "ADMIN")
                            .requestMatchers(HttpMethod.GET, "/api/parametros/**").hasAnyRole("FUNCIONARIO", "ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/parametros/**").hasRole("ADMIN")
                            .requestMatchers("/api/relatorios/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.GET, "/api/usuarios/*/historico-debitos")
                            .hasAnyRole("ALUNO", "PROFESSOR", "FUNCIONARIO", "ADMIN")
                            .requestMatchers("/api/usuarios/**").hasAnyRole("FUNCIONARIO", "ADMIN")
                            .anyRequest().authenticated();
                })
                .oauth2ResourceServer(recurso -> recurso
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(conversorAuth))
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(origensCorsPermitidas);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        cors.setExposedHeaders(List.of("Content-Disposition"));
        cors.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/**", cors);
        return fonte;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(construirChaveHmac())
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(construirChaveHmac()));
    }

    private SecretKey construirChaveHmac() {
        byte[] bytesChave = chaveSecretaJwt.getBytes(StandardCharsets.UTF_8);
        if (bytesChave.length < 32) {
            throw new IllegalStateException(
                    "A propriedade unibiblioteca.jwt.chave-secreta deve possuir ao menos 32 bytes (256 bits)."
            );
        }
        return new SecretKeySpec(bytesChave, "HmacSHA256");
    }
}
