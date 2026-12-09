package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.exception.ParametroInvalidoException;
import br.edu.uea.unibiblioteca.exception.RecursoNaoEncontradoException;
import br.edu.uea.unibiblioteca.exception.RegraNegocioException;
import br.edu.uea.unibiblioteca.model.Multa;
import br.edu.uea.unibiblioteca.model.StatusConta;
import br.edu.uea.unibiblioteca.model.StatusPagamento;
import br.edu.uea.unibiblioteca.model.TipoUsuario;
import br.edu.uea.unibiblioteca.model.Usuario;
import br.edu.uea.unibiblioteca.repository.MultaRepository;
import br.edu.uea.unibiblioteca.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final MultaRepository multaRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, MultaRepository multaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.multaRepository = multaRepository;
    }

    @Transactional
    public Usuario cadastrarUsuario(
            String nome,
            String email,
            String matricula,
            String senhaHash,
            TipoUsuario tipoUsuario,
            StatusConta statusConta
    ) {
        if (nome == null || nome.isBlank() || email == null || email.isBlank() || matricula == null || matricula.isBlank()) {
            throw new ParametroInvalidoException("Nome, e-mail e matrícula são obrigatórios.");
        }
        if (tipoUsuario == null) {
            throw new ParametroInvalidoException("O tipo de usuário é obrigatório.");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(email.trim())) {
            throw new RegraNegocioException("Já existe usuário cadastrado com o e-mail informado.");
        }
        if (usuarioRepository.existsByMatricula(matricula.trim())) {
            throw new RegraNegocioException("Já existe usuário cadastrado com a matrícula informada.");
        }

        Usuario usuario = new Usuario(
                nome.trim(),
                email.trim().toLowerCase(),
                matricula.trim(),
                tipoUsuario,
                statusConta != null ? statusConta : StatusConta.ATIVA
        );
        usuario.setSenhaHash(senhaHash);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizarUsuario(
            Long idUsuario,
            String nome,
            String email,
            String matricula,
            String senhaBrutaOpcional,
            TipoUsuario tipoUsuario,
            StatusConta statusConta
    ) {
        Usuario usuario = buscarPorId(idUsuario);
        if (nome != null && !nome.isBlank()) {
            usuario.setNome(nome.trim());
        }
        if (email != null && !email.isBlank()) {
            String novoEmail = email.trim();
            if (!novoEmail.equalsIgnoreCase(usuario.getEmail())
                    && usuarioRepository.existsByEmailIgnoreCase(novoEmail)) {
                throw new RegraNegocioException("Já existe outro usuário com o e-mail: " + novoEmail);
            }
            usuario.setEmail(novoEmail);
        }
        if (matricula != null && !matricula.isBlank()) {
            String novaMatricula = matricula.trim();
            if (!novaMatricula.equals(usuario.getMatricula())
                    && usuarioRepository.existsByMatricula(novaMatricula)) {
                throw new RegraNegocioException("Já existe outro usuário com a matrícula: " + novaMatricula);
            }
            usuario.setMatricula(novaMatricula);
        }
        if (senhaBrutaOpcional != null && !senhaBrutaOpcional.isBlank()) {
            usuario.setSenhaHash(senhaBrutaOpcional);
        }
        if (tipoUsuario != null) {
            usuario.setTipoUsuario(tipoUsuario);
        }
        if (statusConta != null) {
            usuario.setStatusConta(statusConta);
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void excluirUsuario(Long idUsuario) {
        Usuario usuario = buscarPorId(idUsuario);
        boolean possuiMultaPendente = multaRepository.existsByEmprestimoUsuarioIdUsuarioAndStatusPagamento(
                idUsuario,
                StatusPagamento.PENDENTE
        );
        if (possuiMultaPendente) {
            throw new RegraNegocioException("Não é possível excluir usuário com multas pendentes.");
        }
        usuarioRepository.delete(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado com id: " + idUsuario));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorMatricula(String matricula) {
        return usuarioRepository.findByMatricula(matricula)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado com matrícula: " + matricula));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado com e-mail: " + email));
    }

    @Transactional(readOnly = true)
    public Page<Usuario> listarUsuarios(Specification<Usuario> specification, Pageable pageable) {
        return usuarioRepository.findAll(specification, pageable);
    }

    @Transactional(readOnly = true)
    public void validarUsuarioAptoParaCirculacao(Usuario usuario) {
        if (usuario.getStatusConta() != StatusConta.ATIVA) {
            throw new RegraNegocioException(
                    "Operação bloqueada: a conta do usuário encontra-se " + usuario.getStatusConta() + "."
            );
        }
        boolean possuiMultaPendente = multaRepository.existsByEmprestimoUsuarioIdUsuarioAndStatusPagamento(
                usuario.getIdUsuario(),
                StatusPagamento.PENDENTE
        );
        if (possuiMultaPendente) {
            throw new RegraNegocioException(
                    "Operação bloqueada: o usuário possui multas pendentes de quitação."
            );
        }
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularTotalMultasPendentes(Long idUsuario) {
        List<Multa> multas = multaRepository.findByEmprestimoUsuarioIdUsuarioOrderByDataGeracaoDesc(idUsuario);
        return multas.stream()
                .filter(multa -> multa.getStatusPagamento() == StatusPagamento.PENDENTE)
                .map(Multa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
