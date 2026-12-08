package br.edu.uea.unibiblioteca.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

final class PaginacaoSwaggerUtils {

    private PaginacaoSwaggerUtils() {
    }

    static Pageable limpar(Pageable paginacao) {
        if (paginacao == null || paginacao.isUnpaged() || paginacao.getSort().isUnsorted()) {
            return paginacao;
        }
        List<Sort.Order> ordensReais = paginacao.getSort().stream()
                .filter(ordem -> !ehPlaceholderDoSwagger(ordem.getProperty()))
                .toList();

        return PageRequest.of(
                paginacao.getPageNumber(),
                paginacao.getPageSize(),
                ordensReais.isEmpty() ? Sort.unsorted() : Sort.by(ordensReais)
        );
    }

    private static boolean ehPlaceholderDoSwagger(String propriedade) {
        if (propriedade == null) {
            return true;
        }
        String normalizada = propriedade
                .replace("[", "")
                .replace("]", "")
                .replace("\"", "")
                .replace("'", "")
                .trim();
        return normalizada.isEmpty() || "string".equalsIgnoreCase(normalizada);
    }
}
