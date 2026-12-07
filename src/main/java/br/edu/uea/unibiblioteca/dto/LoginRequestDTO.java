package br.edu.uea.unibiblioteca.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @JsonAlias({"login", "matricula", "username"})
        @NotBlank(message = "Informe o e-mail ou matrícula do usuário.")
        String email,

        @NotBlank(message = "Informe a senha do usuário.")
        String senha
) {
}
