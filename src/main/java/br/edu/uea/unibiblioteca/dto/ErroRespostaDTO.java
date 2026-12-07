package br.edu.uea.unibiblioteca.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ErroRespostaDTO(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<CampoInvalidoDTO> camposInvalidos
) {
    public static ErroRespostaDTO simples(int status, String erro, String mensagem, String caminho) {
        return new ErroRespostaDTO(LocalDateTime.now(), status, erro, mensagem, caminho, List.of());
    }
}
