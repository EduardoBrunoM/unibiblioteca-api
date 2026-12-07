package br.edu.uea.unibiblioteca.security;

import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.Multa;
import br.edu.uea.unibiblioteca.service.EmprestimoService;
import br.edu.uea.unibiblioteca.service.MultaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class AuthLoginERbacFase4Parte2Test {

    private final MockMvc mockMvc;
    private final EmprestimoService emprestimoService;
    private final MultaService multaService;

    @Autowired
    AuthLoginERbacFase4Parte2Test(
            MockMvc mockMvc,
            EmprestimoService emprestimoService,
            MultaService multaService
    ) {
        this.mockMvc = mockMvc;
        this.emprestimoService = emprestimoService;
        this.multaService = multaService;
    }

    @Test
    @DisplayName("Deve autenticar usuarios do seeder dev em POST /api/auth/token e recusar senha incorreta")
    void deveAutenticarUsuariosDoSeederDevERecusarCredenciaisInvalidas() throws Exception {
        mockMvc.perform(post("/api/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "aluno@uea.edu.br",
                                  "senha": "123456"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.perfil").value("ROLE_ALUNO"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty());

        mockMvc.perform(post("/api/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "aluno@uea.edu.br",
                                  "senha": "senha-errada"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("Deve impor RBAC em obras/exemplares (leitura publica, escrita ADMIN/FUNCIONARIO) e emprestimos/multas")
    void deveImporRbacEmAcervoEmprestimosEMultas() throws Exception {
        // 1. Leitura publica de /api/obras e /api/exemplares sem token
        mockMvc.perform(get("/api/obras")).andExpect(status().isOk());
        mockMvc.perform(get("/api/exemplares")).andExpect(status().isOk());

        String tokenAluno = obterToken("aluno@uea.edu.br", "123456");
        String tokenFuncionario = obterToken("funcionario@uea.edu.br", "123456");
        String tokenAdmin = obterToken("admin@uea.edu.br", "123456");

        String novaObraJson = """
                {
                  "titulo": "Arquitetura Hexagonal na Pratica",
                  "autor": "Alistair Cockburn",
                  "isbn": "978-6599990001",
                  "editora": "UEA Press",
                  "categoria": "Arquitetura"
                }
                """;

        // 2. Escrita em /api/obras: negada para ALUNO (403), permitida para ADMIN (201) e FUNCIONARIO (exemplar 201)
        mockMvc.perform(post("/api/obras")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAluno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(novaObraJson))
                .andExpect(status().isForbidden());

        String obraCriada = mockMvc.perform(post("/api/obras")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(novaObraJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long idObra = extrairNumero(obraCriada, "idObra");

        mockMvc.perform(post("/api/exemplares")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFuncionario)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idObra": %d,
                                  "codigoEtiqueta": "UEA-SEC-001"
                                }
                                """.formatted(idObra)))
                .andExpect(status().isCreated());

        // 3. Balcao: ALUNO bloqueado (403), FUNCIONARIO autorizado (201)
        String emprestimoPayload = """
                {
                  "matriculaUsuario": "20261001",
                  "codigoEtiqueta": "UEA-SEC-001"
                }
                """;
        mockMvc.perform(post("/api/emprestimos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAluno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emprestimoPayload))
                .andExpect(status().isForbidden());

        String empJson = mockMvc.perform(post("/api/emprestimos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFuncionario)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emprestimoPayload))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long idEmprestimo = extrairNumero(empJson, "idEmprestimo");

        // 4. Renovacao: FUNCIONARIO bloqueado (403), ALUNO autorizado (200)
        mockMvc.perform(patch("/api/emprestimos/{id}/renovar", idEmprestimo)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFuncionario))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/emprestimos/{id}/renovar", idEmprestimo)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAluno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.qtdRenovacoes").value(1));

        // 5. Devolucao e baixa de multa: exclusivas de ROLE_FUNCIONARIO
        mockMvc.perform(patch("/api/emprestimos/{id}/devolver", idEmprestimo)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFuncionario))
                .andExpect(status().isOk());

        Emprestimo empRef = emprestimoService.buscarDetalhadoPorId(idEmprestimo);
        Multa multa = multaService.gerarMultaPorAtraso(empRef, 2, LocalDateTime.now());

        mockMvc.perform(patch("/api/multas/{id}/baixar", multa.getIdMulta())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAluno))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/multas/{id}/baixar", multa.getIdMulta())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFuncionario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusPagamento").value("PAGA"));
    }

    private String obterToken(String email, String senha) throws Exception {
        String resposta = mockMvc.perform(post("/api/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "senha": "%s"
                                }
                                """.formatted(email, senha)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String chave = "\"accessToken\":\"";
        int inicio = resposta.indexOf(chave) + chave.length();
        int fim = resposta.indexOf('"', inicio);
        return resposta.substring(inicio, fim);
    }

    private long extrairNumero(String json, String campo) {
        String chave = "\"" + campo + "\":";
        int inicio = json.indexOf(chave) + chave.length();
        int cursor = inicio;
        while (cursor < json.length() && (Character.isDigit(json.charAt(cursor)) || json.charAt(cursor) == ' ')) {
            cursor++;
        }
        return Long.parseLong(json.substring(inicio, cursor).trim());
    }
}
