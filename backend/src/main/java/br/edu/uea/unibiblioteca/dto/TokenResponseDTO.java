package br.edu.uea.unibiblioteca.dto;

public record TokenResponseDTO(
        String accessToken,
        String tokenType,
        long expiresIn,
        Long idUsuario,
        String nome,
        String perfil
) {
}
