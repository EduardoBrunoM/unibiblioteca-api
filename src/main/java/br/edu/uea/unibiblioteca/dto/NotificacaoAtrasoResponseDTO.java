package br.edu.uea.unibiblioteca.dto;

import java.time.LocalDateTime;

public record NotificacaoAtrasoResponseDTO(
        int emailsEnviados,
        LocalDateTime executadoEm
) {
}
