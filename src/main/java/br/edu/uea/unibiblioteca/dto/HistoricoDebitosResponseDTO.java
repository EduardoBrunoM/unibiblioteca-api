package br.edu.uea.unibiblioteca.dto;

import java.math.BigDecimal;
import java.util.List;

public record HistoricoDebitosResponseDTO(
        UsuarioResponseDTO usuario,
        List<EmprestimoResponseDTO> emprestimosAtivos,
        List<EmprestimoResponseDTO> historicoEmprestimos,
        List<MultaResponseDTO> multas,
        BigDecimal totalMultasPendentes
) {
}
