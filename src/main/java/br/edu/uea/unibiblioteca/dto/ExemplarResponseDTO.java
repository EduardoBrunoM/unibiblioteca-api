package br.edu.uea.unibiblioteca.dto;

import br.edu.uea.unibiblioteca.model.Exemplar;
import br.edu.uea.unibiblioteca.model.StatusExemplar;

public record ExemplarResponseDTO(
        Long idExemplar,
        String codigoEtiqueta,
        StatusExemplar status,
        Long idObra,
        String tituloObra,
        String isbnObra
) {
    public static ExemplarResponseDTO de(Exemplar exemplar) {
        return new ExemplarResponseDTO(
                exemplar.getIdExemplar(),
                exemplar.getCodigoEtiqueta(),
                exemplar.getStatus(),
                exemplar.getObra().getIdObra(),
                exemplar.getObra().getTitulo(),
                exemplar.getObra().getIsbn()
        );
    }
}
