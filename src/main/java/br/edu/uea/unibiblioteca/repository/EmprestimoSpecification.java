package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.StatusEmprestimo;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class EmprestimoSpecification {

    private EmprestimoSpecification() {
    }

    public static Specification<Emprestimo> comFiltros(
            String matricula,
            String codigoEtiqueta,
            String categoria,
            StatusEmprestimo status,
            LocalDate dataInicio,
            LocalDate dataFim
    ) {
        return (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();

            if (matricula != null && !matricula.isBlank()) {
                filtros.add(cb.equal(root.get("usuario").get("matricula"), matricula.trim()));
            }
            if (codigoEtiqueta != null && !codigoEtiqueta.isBlank()) {
                filtros.add(cb.equal(root.get("exemplar").get("codigoEtiqueta"), codigoEtiqueta.trim()));
            }
            if (categoria != null && !categoria.isBlank()) {
                filtros.add(cb.like(
                        cb.lower(root.get("exemplar").get("obra").get("categoria")),
                        "%" + categoria.trim().toLowerCase() + "%"
                ));
            }
            if (status != null) {
                filtros.add(cb.equal(root.get("status"), status));
            }
            if (dataInicio != null) {
                filtros.add(cb.greaterThanOrEqualTo(root.get("dataEmprestimo"), dataInicio.atStartOfDay()));
            }
            if (dataFim != null) {
                filtros.add(cb.lessThanOrEqualTo(root.get("dataEmprestimo"), dataFim.atTime(LocalTime.MAX)));
            }

            return cb.and(filtros.toArray(Predicate[]::new));
        };
    }
}
