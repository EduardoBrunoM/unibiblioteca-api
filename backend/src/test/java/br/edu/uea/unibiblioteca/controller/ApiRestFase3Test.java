package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.Multa;
import br.edu.uea.unibiblioteca.model.StatusConta;
import br.edu.uea.unibiblioteca.model.TipoUsuario;
import br.edu.uea.unibiblioteca.model.Usuario;
import br.edu.uea.unibiblioteca.service.EmprestimoService;
import br.edu.uea.unibiblioteca.service.MultaService;
import br.edu.uea.unibiblioteca.service.UsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class ApiRestFase3Test {

    private final MockMvc mockMvc;
    private final UsuarioService usuarioService;
    private final EmprestimoService emprestimoService;
    private final MultaService multaService;

    @Autowired
    ApiRestFase3Test(
            MockMvc mockMvc,
            UsuarioService usuarioService,
            EmprestimoService emprestimoService,
            MultaService multaService
    ) {
        this.mockMvc = mockMvc;
        this.usuarioService = usuarioService;
        this.emprestimoService = emprestimoService;
        this.multaService = multaService;
    }

    @Test
    @DisplayName("Deve cadastrar obras/exemplares e consultar com filtro Specification e paginacao padrao size=20")
    void deveConsultarAcervoComFiltrosSpecificationEPaginacaoPadrao() throws Exception {
        mockMvc.perform(post("/api/obras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Sistemas Distribuidos",
                                  "autor": "Coulouris",
                                  "isbn": "978-8582600535",
                                  "editora": "Bookman",
                                  "categoria": "Computacao Distribuida"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idObra").isNumber())
                .andExpect(jsonPath("$.exemplaresDisponiveis").value(0));

        mockMvc.perform(get("/api/obras")
                        .param("titulo", "Distribuidos")
                        .param("categoria", "Computacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tamanhoPagina").value(20))
                .andExpect(jsonPath("$.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.conteudo[0].isbn").value("978-8582600535"));
    }

    @Test
    @DisplayName("Deve executar fluxo REST de emprestimo, renovacao, reserva, devolucao e baixa de multa")
    void deveExecutarFluxoDeCirculacaoReservasDevolucaoEBaixaDeMulta() throws Exception {
        Usuario aluno1 = usuarioService.cadastrarUsuario(
                "Rafael Leitor", "rafael@uea.edu.br", "20269001", "hash", TipoUsuario.ALUNO, StatusConta.ATIVA
        );
        Usuario aluno2 = usuarioService.cadastrarUsuario(
                "Camila Leitora", "camila@uea.edu.br", "20269002", "hash", TipoUsuario.ALUNO, StatusConta.ATIVA
        );

        String respostaObra = mockMvc.perform(post("/api/obras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Algoritmos: Teoria e Pratica",
                                  "autor": "Thomas H. Cormen",
                                  "isbn": "978-8535236996",
                                  "editora": "Elsevier",
                                  "categoria": "Algoritmos"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long idObra = extrairLongJson(respostaObra, "idObra");

        mockMvc.perform(post("/api/exemplares")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idObra": %d,
                                  "codigoEtiqueta": "ETQ-REST-001"
                                }
                                """.formatted(idObra)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DISPONIVEL"));

        // 1. Registrar emprestimo via POST /api/emprestimos
        String respostaEmp = mockMvc.perform(post("/api/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "matriculaUsuario": "20269001",
                                  "codigoEtiqueta": "ETQ-REST-001"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andReturn().getResponse().getContentAsString();

        long idEmprestimo = extrairLongJson(respostaEmp, "idEmprestimo");

        // 2. Renovar online via PATCH /api/emprestimos/{id}/renovar
        mockMvc.perform(patch("/api/emprestimos/{id}/renovar", idEmprestimo)
                        .param("idUsuario", String.valueOf(aluno1.getIdUsuario())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.qtdRenovacoes").value(1));

        // 3. Solicitar reserva com aluno2 (obra possui 0 exemplares disponiveis)
        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idUsuario": %d,
                                  "idObra": %d
                                }
                                """.formatted(aluno2.getIdUsuario(), idObra)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.posicaoFila").value(1));

        // 4. Nova tentativa de renovacao bloqueada por reserva ativa -> HTTP 409
        mockMvc.perform(patch("/api/emprestimos/{id}/renovar", idEmprestimo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // 5. Devolucao fisica via PATCH /api/emprestimos/{id}/devolver
        mockMvc.perform(patch("/api/emprestimos/{id}/devolver", idEmprestimo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDO"));

        // 6. Gerar multa de atraso e quitar via PATCH /api/multas/{id}/baixar
        Emprestimo empRef = emprestimoService.buscarDetalhadoPorId(idEmprestimo);
        Multa multa = multaService.gerarMultaPorAtraso(empRef, 3, LocalDateTime.now());

        mockMvc.perform(patch("/api/multas/{id}/baixar", multa.getIdMulta()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusPagamento").value("PAGA"));
    }

    @Test
    @DisplayName("Deve padronizar erros HTTP 400 (validacao @Valid), 404 (nao encontrado) e 409 (conflito)")
    void deveRetornarErrosPadronizados400E404E409() throws Exception {
        // HTTP 400 - campos obrigatorios invalidos no DTO record
        mockMvc.perform(post("/api/obras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "",
                                  "autor": "",
                                  "isbn": "",
                                  "editora": "",
                                  "categoria": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.camposInvalidos", hasSize(greaterThanOrEqualTo(5))));

        // HTTP 404 - obra inexistente
        mockMvc.perform(get("/api/obras/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // HTTP 409 - ISBN duplicado
        String jsonValido = """
                {
                  "titulo": "Codigo Limpo",
                  "autor": "Robert C. Martin",
                  "isbn": "978-8576082675",
                  "editora": "Alta Books",
                  "categoria": "Engenharia de Software"
                }
                """;
        mockMvc.perform(post("/api/obras").contentType(MediaType.APPLICATION_JSON).content(jsonValido))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/obras").contentType(MediaType.APPLICATION_JSON).content(jsonValido))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    private long extrairLongJson(String json, String campo) {
        String chave = "\"" + campo + "\":";
        int inicio = json.indexOf(chave) + chave.length();
        int cursor = inicio;
        while (cursor < json.length() && (Character.isDigit(json.charAt(cursor)) || json.charAt(cursor) == ' ')) {
            cursor++;
        }
        return Long.parseLong(json.substring(inicio, cursor).trim());
    }
}
