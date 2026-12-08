package br.edu.uea.unibiblioteca.dto;

import br.edu.uea.unibiblioteca.model.StatusConta;
import br.edu.uea.unibiblioteca.model.TipoUsuario;
import br.edu.uea.unibiblioteca.model.Usuario;

public record UsuarioResponseDTO(
        Long idUsuario,
        String nome,
        String email,
        String matricula,
        TipoUsuario tipoUsuario,
        StatusConta statusConta
) {
    public static UsuarioResponseDTO de(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getIdUsuario(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getMatricula(),
                usuario.getTipoUsuario(),
                usuario.getStatusConta()
        );
    }
}
