package br.edu.uea.unibiblioteca.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
public class JwtRolesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final Set<String> PERFIS_UNIBIBLIOTECA = Set.of(
            "ROLE_ADMIN",
            "ROLE_FUNCIONARIO",
            "ROLE_PROFESSOR",
            "ROLE_ALUNO"
    );

    @Override
    public Collection<GrantedAuthority> convert(Jwt token) {
        Set<GrantedAuthority> autoridades = new LinkedHashSet<>();

        for (String bruto : extrairValoresDePerfis(token)) {
            String normalizado = normalizarNomeDeRole(bruto);
            if (PERFIS_UNIBIBLIOTECA.contains(normalizado)) {
                autoridades.add(new SimpleGrantedAuthority(normalizado));
            }
        }
        return List.copyOf(autoridades);
    }

    private List<String> extrairValoresDePerfis(Jwt token) {
        List<String> encontrados = new ArrayList<>();
        coletarClaim(token.getClaim("roles"), encontrados);
        coletarClaim(token.getClaim("role"), encontrados);
        coletarClaim(token.getClaim("scope"), encontrados);
        return encontrados;
    }

    private void coletarClaim(Object valorClaim, List<String> destino) {
        if (valorClaim instanceof String texto && !texto.isBlank()) {
            for (String item : texto.trim().split("[\\s,]+")) {
                if (!item.isBlank()) {
                    destino.add(item);
                }
            }
        } else if (valorClaim instanceof Collection<?> lista) {
            for (Object elem : lista) {
                if (elem != null && !elem.toString().isBlank()) {
                    destino.add(elem.toString().trim());
                }
            }
        }
    }

    private String normalizarNomeDeRole(String valor) {
        String maiusculo = valor.trim().toUpperCase();
        return maiusculo.startsWith("ROLE_") ? maiusculo : "ROLE_" + maiusculo;
    }
}
