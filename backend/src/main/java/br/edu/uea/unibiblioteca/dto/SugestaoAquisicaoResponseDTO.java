package br.edu.uea.unibiblioteca.dto;

import br.edu.uea.unibiblioteca.model.StatusSugestao;
import br.edu.uea.unibiblioteca.model.SugestaoAquisicao;

import java.time.LocalDateTime;

public record SugestaoAquisicaoResponseDTO(
        Long idSugestao,
        Long idProfessor,
        String nomeProfessor,
        String titulo,
        String autor,
        String editora,
        String edicao,
        String disciplina,
        StatusSugestao status,
        LocalDateTime dataSugestao
) {
    public static SugestaoAquisicaoResponseDTO de(SugestaoAquisicao sugestao) {
        return new SugestaoAquisicaoResponseDTO(
                sugestao.getIdSugestao(),
                sugestao.getProfessor().getIdUsuario(),
                sugestao.getProfessor().getNome(),
                sugestao.getTitulo(),
                sugestao.getAutor(),
                sugestao.getEditora(),
                sugestao.getEdicao(),
                sugestao.getDisciplina(),
                sugestao.getStatus(),
                sugestao.getDataSugestao()
        );
    }
}
