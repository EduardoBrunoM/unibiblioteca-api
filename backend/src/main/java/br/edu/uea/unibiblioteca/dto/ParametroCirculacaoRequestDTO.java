package br.edu.uea.unibiblioteca.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ParametroCirculacaoRequestDTO(
        @NotNull(message = "A taxa de multa diária é obrigatória.")
        @Positive(message = "A taxa de multa diária deve ser maior que zero.")
        BigDecimal taxaMultaDiaria,

        @NotNull(message = "O prazo em dias do aluno é obrigatório.")
        @Positive(message = "O prazo do aluno deve ser maior que zero.")
        Integer prazoDiasAluno,

        @NotNull(message = "O limite de obras do aluno é obrigatório.")
        @Positive(message = "O limite de obras do aluno deve ser maior que zero.")
        Integer limiteObrasAluno,

        @NotNull(message = "O prazo em dias do professor é obrigatório.")
        @Positive(message = "O prazo do professor deve ser maior que zero.")
        Integer prazoDiasProfessor,

        @NotNull(message = "O limite de obras do professor é obrigatório.")
        @Positive(message = "O limite de obras do professor deve ser maior que zero.")
        Integer limiteObrasProfessor,

        @NotNull(message = "O prazo de renovação em dias é obrigatório.")
        @Positive(message = "O prazo de renovação deve ser maior que zero.")
        Integer prazoRenovacaoDias,

        @NotNull(message = "O limite máximo de renovações é obrigatório.")
        @PositiveOrZero(message = "O limite máximo de renovações não pode ser negativo.")
        Integer limiteMaxRenovacoes
) {
}
