package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.exception.ParametroInvalidoException;
import br.edu.uea.unibiblioteca.exception.RegraNegocioException;
import br.edu.uea.unibiblioteca.model.SugestaoAquisicao;
import br.edu.uea.unibiblioteca.model.TipoUsuario;
import br.edu.uea.unibiblioteca.model.Usuario;
import br.edu.uea.unibiblioteca.repository.SugestaoAquisicaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SugestaoAquisicaoService {

    private final SugestaoAquisicaoRepository sugestaoRepository;
    private final UsuarioService usuarioService;

    public SugestaoAquisicaoService(
            SugestaoAquisicaoRepository sugestaoRepository,
            UsuarioService usuarioService
    ) {
        this.sugestaoRepository = sugestaoRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public SugestaoAquisicao sugerirAquisicao(
            Long idProfessor,
            String titulo,
            String autor,
            String editora,
            String edicao,
            String disciplina
    ) {
        if (titulo == null || titulo.isBlank()
                || autor == null || autor.isBlank()
                || editora == null || editora.isBlank()
                || edicao == null || edicao.isBlank()
                || disciplina == null || disciplina.isBlank()) {
            throw new ParametroInvalidoException(
                    "Título, autor, editora, edição e disciplina são obrigatórios na sugestão de aquisição."
            );
        }

        Usuario professor = usuarioService.buscarPorId(idProfessor);
        if (professor.getTipoUsuario() != TipoUsuario.PROFESSOR) {
            throw new RegraNegocioException("Apenas usuários com perfil PROFESSOR podem enviar sugestões de aquisição.");
        }

        SugestaoAquisicao sugestao = new SugestaoAquisicao(
                titulo.trim(),
                autor.trim(),
                editora.trim(),
                edicao.trim(),
                disciplina.trim(),
                LocalDateTime.now(),
                professor
        );
        return sugestaoRepository.save(sugestao);
    }

    @Transactional(readOnly = true)
    public Page<SugestaoAquisicao> listarSugestoes(Specification<SugestaoAquisicao> specification, Pageable pageable) {
        return sugestaoRepository.findAll(specification, pageable);
    }
}
