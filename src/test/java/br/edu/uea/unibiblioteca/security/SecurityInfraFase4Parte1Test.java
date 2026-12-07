package br.edu.uea.unibiblioteca.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityInfraFase4Parte1Test {

    private final MockMvc mockMvc;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    private final JwtRolesConverter jwtRolesConverter;

    @Autowired
    SecurityInfraFase4Parte1Test(
            MockMvc mockMvc,
            BCryptPasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            JwtDecoder jwtDecoder,
            JwtRolesConverter jwtRolesConverter
    ) {
        this.mockMvc = mockMvc;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
        this.jwtRolesConverter = jwtRolesConverter;
    }

    @Test
    @DisplayName("Deve validar BCryptPasswordEncoder, ciclo JwtEncoder/JwtDecoder e mapeamento das 4 roles")
    void deveValidarBeansCriptograficosEMapeamentoDasQuatroRoles() {
        String hash = passwordEncoder.encode("SenhaForte#2026");
        assertThat(passwordEncoder.matches("SenhaForte#2026", hash)).isTrue();

        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("unibiblioteca-api")
                .subject("admin@uea.edu.br")
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(3600))
                .claim("roles", List.of("ADMIN", "ROLE_FUNCIONARIO", "PROFESSOR", "ROLE_ALUNO", "VISITANTE_INVALIDO"))
                .build();

        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String valorToken = jwtEncoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();

        Jwt decodificado = jwtDecoder.decode(valorToken);
        assertThat(decodificado.getSubject()).isEqualTo("admin@uea.edu.br");

        Collection<GrantedAuthority> autoridades = jwtRolesConverter.convert(decodificado);
        assertThat(autoridades)
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly(
                        "ROLE_ADMIN",
                        "ROLE_FUNCIONARIO",
                        "ROLE_PROFESSOR",
                        "ROLE_ALUNO"
                );
    }

    @Test
    @DisplayName("Deve exigir autenticacao JWT stateless nas rotas protegidas")
    void deveExigirAutenticacaoStatelessNasRotasProtegidas() throws Exception {
        mockMvc.perform(get("/api/reservas"))
                .andExpect(status().isUnauthorized());

        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("aluno@uea.edu.br")
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(1800))
                .claim("role", "ROLE_ALUNO")
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)
        ).getTokenValue();

        MvcResult resposta = mockMvc.perform(get("/api/reservas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(resposta.getRequest().getSession(false)).isNull();
    }
}
