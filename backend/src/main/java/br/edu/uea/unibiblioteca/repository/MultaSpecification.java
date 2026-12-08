package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Multa;
import br.edu.uea.unibiblioteca.model.StatusPagamento;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class MultaSpecification {

    private MultaSpecification() {
    }

    public static Specification<Multa> comFiltros(
            Long idUsuario,
            String matricula,
            StatusPagamento statusPagamento
    ) {
        return (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();

            if (idUsuario != null) {
                filtros.add(cb.equal(root.get("emprestimo").get("usuario").get("idUsuario"), idUsuario));
            }
            if (matricula != null && !matricula.isBlank()) {
                filtros.add(cb.equal(root.get("emprestimo").get("usuario").get("matricula"), matricula.trim()));
            }
            if (statusPagamento != null) {
                filtros.add(cb.equal(root.get("statusPagamento"), statusPagamento));
            }

            return cb.and(filtros.toArray(Predicate[]::new));
        };
    }
}
