package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Exemplar;
import br.edu.uea.unibiblioteca.model.StatusExemplar;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ExemplarSpecification {

    private ExemplarSpecification() {
    }

    public static Specification<Exemplar> comFiltros(
            Long idObra,
            String codigoEtiqueta,
            StatusExemplar status
    ) {
        return (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();

            if (idObra != null) {
                filtros.add(cb.equal(root.get("obra").get("idObra"), idObra));
            }
            if (codigoEtiqueta != null && !codigoEtiqueta.isBlank()) {
                filtros.add(cb.like(
                        cb.lower(root.get("codigoEtiqueta")),
                        "%" + codigoEtiqueta.trim().toLowerCase() + "%"
                ));
            }
            if (status != null) {
                filtros.add(cb.equal(root.get("status"), status));
            }

            return cb.and(filtros.toArray(Predicate[]::new));
        };
    }
}
