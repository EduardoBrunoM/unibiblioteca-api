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
