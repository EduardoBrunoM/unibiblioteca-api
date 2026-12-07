package br.edu.uea.unibiblioteca.dto;

import br.edu.uea.unibiblioteca.model.ParametroCirculacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ParametroCirculacaoResponseDTO(
        BigDecimal taxaMultaDiaria,
        Integer prazoDiasAluno,
        Integer limiteObrasAluno,
        Integer prazoDiasProfessor,
        Integer limiteObrasProfessor,
        Integer prazoRenovacaoDias,
        Integer limiteMaxRenovacoes,
        LocalDateTime atualizadoEm
) {
    public static ParametroCirculacaoResponseDTO de(ParametroCirculacao parametro) {
        return new ParametroCirculacaoResponseDTO(
                parametro.getTaxaMultaDiaria(),
                parametro.getPrazoDiasAluno(),
                parametro.getLimiteObrasAluno(),
                parametro.getPrazoDiasProfessor(),
                parametro.getLimiteObrasProfessor(),
                parametro.getPrazoRenovacaoDias(),
                parametro.getLimiteMaxRenovacoes(),
                parametro.getAtualizadoEm()
        );
    }
}
