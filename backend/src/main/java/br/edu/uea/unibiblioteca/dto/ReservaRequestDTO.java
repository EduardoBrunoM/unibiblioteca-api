package br.edu.uea.unibiblioteca.dto;

import jakarta.validation.constraints.NotNull;

public record ReservaRequestDTO(
        @NotNull(message = "O identificador do usuário é obrigatório.")
        Long idUsuario,

        @NotNull(message = "O identificador da obra é obrigatório.")
        Long idObra
) {
}
