package br.edu.uea.unibiblioteca.dto;

import br.edu.uea.unibiblioteca.model.Reserva;
import br.edu.uea.unibiblioteca.model.StatusReserva;

import java.time.LocalDateTime;

public record ReservaResponseDTO(
        Long idReserva,
        Long idUsuario,
        String nomeUsuario,
        String matriculaUsuario,
        Long idObra,
        String tituloObra,
        LocalDateTime dataReserva,
        Integer posicaoFila,
        StatusReserva status
) {
    public static ReservaResponseDTO de(Reserva reserva) {
        return new ReservaResponseDTO(
                reserva.getIdReserva(),
                reserva.getUsuario().getIdUsuario(),
                reserva.getUsuario().getNome(),
                reserva.getUsuario().getMatricula(),
                reserva.getObra().getIdObra(),
                reserva.getObra().getTitulo(),
                reserva.getDataReserva(),
                reserva.getPosicaoFila(),
                reserva.getStatus()
        );
    }
}
