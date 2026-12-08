package br.edu.uea.unibiblioteca.security;

import br.edu.uea.unibiblioteca.dto.TokenResponseDTO;
import br.edu.uea.unibiblioteca.exception.CredenciaisInvalidasException;
import br.edu.uea.unibiblioteca.model.StatusConta;
import br.edu.uea.unibiblioteca.model.Usuario;
import br.edu.uea.unibiblioteca.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AutenticacaoJwtService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final long expiracaoSegundos;

    public AutenticacaoJwtService(
            UsuarioRepository usuarioRepository,
            BCryptPasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            @Value("${unibiblioteca.jwt.expiracao-segundos:3600}") long expiracaoSegundos
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.expiracaoSegundos = expiracaoSegundos;
    }

    @Transactional(readOnly = true)
    public TokenResponseDTO autenticarEGerarToken(String identificador, String senhaBruta) {
        String chaveBusca = identificador.trim();
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(chaveBusca)
                .or(() -> usuarioRepository.findByMatricula(chaveBusca))
                .orElseThrow(() -> new CredenciaisInvalidasException("Credenciais inválidas."));

        if (usuario.getSenhaHash() == null || !passwordEncoder.matches(senhaBruta, usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException("Credenciais inválidas.");
        }
        if (usuario.getStatusConta() != StatusConta.ATIVA) {
            throw new CredenciaisInvalidasException("Conta não está ativa para autenticação.");
        }

        String roleOficial = "ROLE_" + usuario.getTipoUsuario().name();
        Instant agora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("unibiblioteca-api")
                .subject(usuario.getEmail())
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(expiracaoSegundos))
                .claim("idUsuario", usuario.getIdUsuario())
                .claim("matricula", usuario.getMatricula())
                .claim("nome", usuario.getNome())
                .claim("roles", List.of(roleOficial))
                .build();

        String jwtAssinado = jwtEncoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)
        ).getTokenValue();

        return new TokenResponseDTO(
                jwtAssinado,
                "Bearer",
                expiracaoSegundos,
                usuario.getIdUsuario(),
                usuario.getNome(),
                roleOficial
        );
    }
}
