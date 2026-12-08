package br.edu.uea.unibiblioteca.repository;

import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.Exemplar;
import br.edu.uea.unibiblioteca.model.Obra;
import br.edu.uea.unibiblioteca.model.StatusConta;
import br.edu.uea.unibiblioteca.model.StatusEmprestimo;
import br.edu.uea.unibiblioteca.model.StatusExemplar;
import br.edu.uea.unibiblioteca.model.TipoUsuario;
import br.edu.uea.unibiblioteca.model.Usuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("dev")
class DominioPersistenciaTest {

    private final UsuarioRepository usuarioRepository;
    private final ObraRepository obraRepository;
    private final ExemplarRepository exemplarRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final EntityManager entityManager;

    @Autowired
    DominioPersistenciaTest(
            UsuarioRepository usuarioRepository,
            ObraRepository obraRepository,
            ExemplarRepository exemplarRepository,
            EmprestimoRepository emprestimoRepository,
            EntityManager entityManager
    ) {
        this.usuarioRepository = usuarioRepository;
        this.obraRepository = obraRepository;
        this.exemplarRepository = exemplarRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.entityManager = entityManager;
    }

    @Test
    @DisplayName("Deve persistir e reler do H2 uma Obra com Exemplar e Emprestimo associado")
    void devePersistirERelerObraComExemplarEEmprestimoAssociado() {
        Usuario aluno = new Usuario(
                "Ana Souza",
                "ana.souza@uea.edu.br",
                "2026010001",
                TipoUsuario.ALUNO,
                StatusConta.ATIVA
        );
        Usuario alunoSalvo = usuarioRepository.save(aluno);

        Obra obra = new Obra(
                "Arquitetura Limpa",
                "Robert C. Martin",
                "978-8550804606",
                "Alta Books",
                "Engenharia de Software"
        );
        Exemplar exemplar = new Exemplar("UEA-LIV-0001", StatusExemplar.EMPRESTADO, obra);
        obra.adicionarExemplar(exemplar);
        Obra obraSalva = obraRepository.save(obra);

        Exemplar exemplarSalvo = obraSalva.getExemplares().getFirst();
        LocalDateTime agora = LocalDateTime.of(2026, 12, 6, 14, 0);
        LocalDateTime devolucaoPrevista = agora.plusDays(14);

        Emprestimo emprestimo = new Emprestimo(agora, devolucaoPrevista, alunoSalvo, exemplarSalvo);
        Emprestimo emprestimoSalvo = emprestimoRepository.save(emprestimo);

        // Forca o envio de INSERTs ao H2 e limpa o cache de 1o nivel para garantir releitura real do banco
        entityManager.flush();
        entityManager.clear();

        Obra obraRelida = obraRepository.findComExemplaresByIdObra(obraSalva.getIdObra()).orElseThrow();
        assertThat(obraRelida.getTitulo()).isEqualTo("Arquitetura Limpa");
        assertThat(obraRelida.getIsbn()).isEqualTo("978-8550804606");
        assertThat(obraRelida.getExemplares()).hasSize(1);

        Exemplar exemplarRelido = exemplarRepository.findByCodigoEtiqueta("UEA-LIV-0001").orElseThrow();
        assertThat(exemplarRelido.getStatus()).isEqualTo(StatusExemplar.EMPRESTADO);
        assertThat(exemplarRelido.getObra().getIdObra()).isEqualTo(obraRelida.getIdObra());

        List<Emprestimo> emprestimosDoExemplar = emprestimoRepository.findByExemplarIdExemplar(exemplarRelido.getIdExemplar());
        assertThat(emprestimosDoExemplar).hasSize(1);

        Emprestimo emprestimoRelido = emprestimoRepository
                .findDetalhadoByIdEmprestimo(emprestimoSalvo.getIdEmprestimo())
                .orElseThrow();

        assertThat(emprestimoRelido.getStatus()).isEqualTo(StatusEmprestimo.ATIVO);
        assertThat(emprestimoRelido.getQtdRenovacoes()).isZero();
        assertThat(emprestimoRelido.getDataEmprestimo()).isEqualTo(agora);
        assertThat(emprestimoRelido.getDataDevolucaoPrevista()).isEqualTo(devolucaoPrevista);
        assertThat(emprestimoRelido.getDataDevolucaoEfetiva()).isNull();
        assertThat(emprestimoRelido.getUsuario().getMatricula()).isEqualTo("2026010001");
        assertThat(emprestimoRelido.getExemplar().getCodigoEtiqueta()).isEqualTo("UEA-LIV-0001");
        assertThat(emprestimoRelido.getExemplar().getObra().getTitulo()).isEqualTo("Arquitetura Limpa");
    }
}
