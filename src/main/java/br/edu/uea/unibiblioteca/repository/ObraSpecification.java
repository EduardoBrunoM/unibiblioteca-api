package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Obra;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ObraSpecification {

    private ObraSpecification() {
    }

    public static Specification<Obra> comFiltros(
            String titulo,
            String autor,
            String isbn,
            String categoria
    ) {
        return (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();

            if (titulo != null && !titulo.isBlank()) {
                filtros.add(cb.like(cb.lower(root.get("titulo")), "%" + titulo.trim().toLowerCase() + "%"));
            }
            if (autor != null && !autor.isBlank()) {
                filtros.add(cb.like(cb.lower(root.get("autor")), "%" + autor.trim().toLowerCase() + "%"));
            }
            if (isbn != null && !isbn.isBlank()) {
                filtros.add(cb.equal(cb.lower(root.get("isbn")), isbn.trim().toLowerCase()));
            }
            if (categoria != null && !categoria.isBlank()) {
                filtros.add(cb.like(cb.lower(root.get("categoria")), "%" + categoria.trim().toLowerCase() + "%"));
            }

            return cb.and(filtros.toArray(Predicate[]::new));
        };
    }
}
