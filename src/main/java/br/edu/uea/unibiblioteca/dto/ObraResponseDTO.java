package br.edu.uea.unibiblioteca.dto;

import br.edu.uea.unibiblioteca.model.Obra;

public record ObraResponseDTO(
        Long idObra,
        String titulo,
        String autor,
        String isbn,
        String editora,
        String categoria,
        long totalExemplares,
        long exemplaresDisponiveis
) {
    public static ObraResponseDTO de(Obra obra, long totalExemplares, long exemplaresDisponiveis) {
        return new ObraResponseDTO(
                obra.getIdObra(),
                obra.getTitulo(),
                obra.getAutor(),
                obra.getIsbn(),
                obra.getEditora(),
                obra.getCategoria(),
                totalExemplares,
                exemplaresDisponiveis
        );
    }
}
