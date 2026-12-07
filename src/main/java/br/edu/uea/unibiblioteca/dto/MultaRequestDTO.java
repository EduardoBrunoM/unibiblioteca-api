package br.edu.uea.unibiblioteca.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MultaRequestDTO(
        @NotNull(message = "O identificador do empréstimo é obrigatório.")
        Long idEmprestimo,

        @NotNull(message = "O valor da multa é obrigatório.")
        @Positive(message = "O valor da multa deve ser maior que zero.")
        BigDecimal valor
) {
}
