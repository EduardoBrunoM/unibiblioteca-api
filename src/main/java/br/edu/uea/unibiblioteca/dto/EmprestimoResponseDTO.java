package br.edu.uea.unibiblioteca.dto;

import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.StatusEmprestimo;

import java.time.LocalDateTime;

public record EmprestimoResponseDTO(
        Long idEmprestimo,
        Long idUsuario,
        String nomeUsuario,
        String matriculaUsuario,
        Long idExemplar,
        String codigoEtiqueta,
        Long idObra,
        String tituloObra,
        LocalDateTime dataEmprestimo,
        LocalDateTime dataDevolucaoPrevista,
        LocalDateTime dataDevolucaoEfetiva,
        Integer qtdRenovacoes,
        StatusEmprestimo status,
        MultaResponseDTO multa
) {
    public static EmprestimoResponseDTO de(Emprestimo emprestimo) {
        return new EmprestimoResponseDTO(
                emprestimo.getIdEmprestimo(),
                emprestimo.getUsuario().getIdUsuario(),
                emprestimo.getUsuario().getNome(),
                emprestimo.getUsuario().getMatricula(),
                emprestimo.getExemplar().getIdExemplar(),
                emprestimo.getExemplar().getCodigoEtiqueta(),
                emprestimo.getExemplar().getObra().getIdObra(),
                emprestimo.getExemplar().getObra().getTitulo(),
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataDevolucaoPrevista(),
                emprestimo.getDataDevolucaoEfetiva(),
                emprestimo.getQtdRenovacoes(),
                emprestimo.getStatus(),
                MultaResponseDTO.de(emprestimo.getMulta())
        );
    }
}
