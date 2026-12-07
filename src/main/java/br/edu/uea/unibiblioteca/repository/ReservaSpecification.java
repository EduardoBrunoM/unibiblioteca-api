package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Reserva;
import br.edu.uea.unibiblioteca.model.StatusReserva;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ReservaSpecification {

    private ReservaSpecification() {
    }

    public static Specification<Reserva> comFiltros(Long idUsuario, Long idObra, StatusReserva status) {
        return (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();

            if (idUsuario != null) {
                filtros.add(cb.equal(root.get("usuario").get("idUsuario"), idUsuario));
            }
            if (idObra != null) {
                filtros.add(cb.equal(root.get("obra").get("idObra"), idObra));
            }
            if (status != null) {
                filtros.add(cb.equal(root.get("status"), status));
            }

            return cb.and(filtros.toArray(Predicate[]::new));
        };
    }
}
