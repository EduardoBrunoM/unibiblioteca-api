package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.model.Exemplar;
import br.edu.uea.unibiblioteca.model.Obra;
import br.edu.uea.unibiblioteca.model.ParametroCirculacao;
import br.edu.uea.unibiblioteca.model.StatusConta;
import br.edu.uea.unibiblioteca.model.StatusExemplar;
import br.edu.uea.unibiblioteca.model.TipoUsuario;
import br.edu.uea.unibiblioteca.model.Usuario;
import br.edu.uea.unibiblioteca.repository.ObraRepository;
import br.edu.uea.unibiblioteca.repository.ParametroCirculacaoRepository;
import br.edu.uea.unibiblioteca.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
@ConditionalOnProperty(name = "unibiblioteca.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DevDataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ObraRepository obraRepository;
    private final ParametroCirculacaoRepository parametroRepository;
    private final BCryptPasswordEncoder encoder;

    public DevDataInitializer(
            UsuarioRepository usuarioRepository,
            ObraRepository obraRepository,
            ParametroCirculacaoRepository parametroRepository,
            BCryptPasswordEncoder encoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.obraRepository = obraRepository;
        this.parametroRepository = parametroRepository;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (parametroRepository.count() == 0) {
            parametroRepository.save(ParametroCirculacao.criarPadrao());
        }

        String senhaPadrao = encoder.encode("123456");
        garantirUsuario("Aluno Exemplo UEA", "aluno@uea.edu.br", "20261001", senhaPadrao, TipoUsuario.ALUNO);
        garantirUsuario("Professor Exemplo UEA", "professor@uea.edu.br", "20262001", senhaPadrao, TipoUsuario.PROFESSOR);
        garantirUsuario("Funcionario Balcao UEA", "funcionario@uea.edu.br", "20263001", senhaPadrao, TipoUsuario.FUNCIONARIO);
        garantirUsuario("Administrador UEA", "admin@uea.edu.br", "20264001", senhaPadrao, TipoUsuario.ADMIN);

        if (obraRepository.count() > 0) {
            return;
        }

        Obra obraDisponivel = new Obra(
                "Engenharia de Software Moderna",
                "Marco Tulio Valente",
                "978-6500019506",
                "Independente",
                "Engenharia de Software"
        );
        obraDisponivel.adicionarExemplar(new Exemplar("UEA-ESM-001", StatusExemplar.DISPONIVEL, obraDisponivel));
        obraDisponivel.adicionarExemplar(new Exemplar("UEA-ESM-002", StatusExemplar.DISPONIVEL, obraDisponivel));
        obraRepository.save(obraDisponivel);

        Obra obraEsgotada = new Obra(
                "Sistemas Operacionais Modernos",
                "Andrew S. Tanenbaum",
                "978-8543005676",
                "Pearson",
                "Sistemas de Computacao"
        );
        obraEsgotada.adicionarExemplar(new Exemplar("UEA-SOM-001", StatusExemplar.INDISPONIVEL, obraEsgotada));
        obraRepository.save(obraEsgotada);
    }

    private void garantirUsuario(
            String nome,
            String email,
            String matricula,
            String senhaHash,
            TipoUsuario tipo
    ) {
        if (usuarioRepository.existsByEmailIgnoreCase(email) || usuarioRepository.existsByMatricula(matricula)) {
            return;
        }
        Usuario usuario = new Usuario(nome, email, matricula, tipo, StatusConta.ATIVA);
        usuario.setSenhaHash(senhaHash);
        usuarioRepository.save(usuario);
    }
}
