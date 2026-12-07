package br.edu.uea.unibiblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ExemplarRequestDTO(
        @NotNull(message = "O identificador da obra é obrigatório.")
        Long idObra,

        @NotBlank(message = "O código de etiqueta é obrigatório.")
        @Size(max = 50, message = "O código de etiqueta deve ter no máximo 50 caracteres.")
        String codigoEtiqueta
) {
}
