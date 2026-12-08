package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.dto.LoginRequestDTO;
import br.edu.uea.unibiblioteca.dto.TokenResponseDTO;
import br.edu.uea.unibiblioteca.dto.UsuarioResponseDTO;
import br.edu.uea.unibiblioteca.security.AutenticacaoJwtService;
import br.edu.uea.unibiblioteca.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AutenticacaoJwtService autenticacaoJwtService;
    private final UsuarioService usuarioService;

    public AuthController(
            AutenticacaoJwtService autenticacaoJwtService,
            UsuarioService usuarioService
    ) {
        this.autenticacaoJwtService = autenticacaoJwtService;
        this.usuarioService = usuarioService;
    }

    @PostMapping({"/token", "/login"})
    public TokenResponseDTO emitirTokenBearer(@Valid @RequestBody LoginRequestDTO payload) {
        return autenticacaoJwtService.autenticarEGerarToken(payload.email(), payload.senha());
    }

    @GetMapping("/me")
    public UsuarioResponseDTO perfilAutenticado(@AuthenticationPrincipal Jwt jwt) {
        return UsuarioResponseDTO.de(usuarioService.buscarPorEmail(jwt.getSubject()));
    }
}
