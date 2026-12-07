package br.edu.uea.unibiblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmprestimoRequestDTO(
        @NotBlank(message = "A matrícula do usuário é obrigatória.")
        @Size(max = 30, message = "A matrícula deve ter no máximo 30 caracteres.")
        String matriculaUsuario,

        @NotBlank(message = "O código de etiqueta do exemplar é obrigatório.")
        @Size(max = 50, message = "O código de etiqueta deve ter no máximo 50 caracteres.")
        String codigoEtiqueta
) {
}
