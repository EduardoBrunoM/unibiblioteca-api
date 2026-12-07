package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.StatusConta;
import br.edu.uea.unibiblioteca.model.TipoUsuario;
import br.edu.uea.unibiblioteca.model.Usuario;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class UsuarioSpecification {

    private UsuarioSpecification() {
    }

    public static Specification<Usuario> comFiltros(
            String nome,
            String matricula,
            TipoUsuario tipoUsuario,
            StatusConta statusConta
    ) {
        return (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();

            if (nome != null && !nome.isBlank()) {
                filtros.add(cb.like(cb.lower(root.get("nome")), "%" + nome.trim().toLowerCase() + "%"));
            }
            if (matricula != null && !matricula.isBlank()) {
                filtros.add(cb.equal(root.get("matricula"), matricula.trim()));
            }
            if (tipoUsuario != null) {
                filtros.add(cb.equal(root.get("tipoUsuario"), tipoUsuario));
            }
            if (statusConta != null) {
                filtros.add(cb.equal(root.get("statusConta"), statusConta));
            }

            return cb.and(filtros.toArray(Predicate[]::new));
        };
    }
}
