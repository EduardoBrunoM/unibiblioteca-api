package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.StatusSugestao;
import br.edu.uea.unibiblioteca.model.SugestaoAquisicao;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class SugestaoAquisicaoSpecification {

    private SugestaoAquisicaoSpecification() {
    }

    public static Specification<SugestaoAquisicao> comFiltros(
            Long idProfessor,
            String disciplina,
            StatusSugestao status
    ) {
        return (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();

            if (idProfessor != null) {
                filtros.add(cb.equal(root.get("professor").get("idUsuario"), idProfessor));
            }
            if (disciplina != null && !disciplina.isBlank()) {
                filtros.add(cb.like(cb.lower(root.get("disciplina")), "%" + disciplina.trim().toLowerCase() + "%"));
            }
            if (status != null) {
                filtros.add(cb.equal(root.get("status"), status));
            }

            return cb.and(filtros.toArray(Predicate[]::new));
        };
    }
}
