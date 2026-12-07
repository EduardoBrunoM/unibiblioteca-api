package br.edu.uea.unibiblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ObraRequestDTO(
        @NotBlank(message = "O título é obrigatório.")
        @Size(max = 200, message = "O título deve ter no máximo 200 caracteres.")
        String titulo,

        @NotBlank(message = "O autor é obrigatório.")
        @Size(max = 150, message = "O autor deve ter no máximo 150 caracteres.")
        String autor,

        @NotBlank(message = "O ISBN é obrigatório.")
        @Size(max = 20, message = "O ISBN deve ter no máximo 20 caracteres.")
        String isbn,

        @NotBlank(message = "A editora é obrigatória.")
        @Size(max = 120, message = "A editora deve ter no máximo 120 caracteres.")
        String editora,

        @NotBlank(message = "A categoria é obrigatória.")
        @Size(max = 80, message = "A categoria deve ter no máximo 80 caracteres.")
        String categoria
) {
}
