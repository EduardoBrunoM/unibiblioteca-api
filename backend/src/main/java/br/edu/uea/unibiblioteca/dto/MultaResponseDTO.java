package br.edu.uea.unibiblioteca.dto;

import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.Multa;
import br.edu.uea.unibiblioteca.model.StatusPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MultaResponseDTO(
        Long idMulta,
        Long idEmprestimo,
        Long idUsuario,
        String nomeUsuario,
        String matriculaUsuario,
        String tituloObra,
        BigDecimal valor,
        LocalDateTime dataGeracao,
        LocalDateTime dataPagamento,
        StatusPagamento statusPagamento
) {
    public static MultaResponseDTO de(Multa multa) {
        if (multa == null) {
            return null;
        }
        Emprestimo emp = multa.getEmprestimo();
        return new MultaResponseDTO(
                multa.getIdMulta(),
                emp.getIdEmprestimo(),
                emp.getUsuario().getIdUsuario(),
                emp.getUsuario().getNome(),
                emp.getUsuario().getMatricula(),
                emp.getExemplar().getObra().getTitulo(),
                multa.getValor(),
                multa.getDataGeracao(),
                multa.getDataPagamento(),
                multa.getStatusPagamento()
        );
    }
}
