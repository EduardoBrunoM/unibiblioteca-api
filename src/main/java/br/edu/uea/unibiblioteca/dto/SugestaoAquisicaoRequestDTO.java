package br.edu.uea.unibiblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SugestaoAquisicaoRequestDTO(
        @NotNull(message = "O identificador do professor é obrigatório.")
        Long idProfessor,

        @NotBlank(message = "O título é obrigatório.")
        @Size(max = 200, message = "O título deve ter no máximo 200 caracteres.")
        String titulo,

        @NotBlank(message = "O autor é obrigatório.")
        @Size(max = 150, message = "O autor deve ter no máximo 150 caracteres.")
        String autor,

        @NotBlank(message = "A editora é obrigatória.")
        @Size(max = 120, message = "A editora deve ter no máximo 120 caracteres.")
        String editora,

        @NotBlank(message = "A edição é obrigatória.")
        @Size(max = 50, message = "A edição deve ter no máximo 50 caracteres.")
        String edicao,

        @NotBlank(message = "A disciplina é obrigatória.")
        @Size(max = 120, message = "A disciplina deve ter no máximo 120 caracteres.")
        String disciplina
) {
}
