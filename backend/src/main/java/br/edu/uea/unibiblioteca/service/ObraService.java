package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.exception.ParametroInvalidoException;
import br.edu.uea.unibiblioteca.exception.RecursoNaoEncontradoException;
import br.edu.uea.unibiblioteca.exception.RegraNegocioException;
import br.edu.uea.unibiblioteca.model.Obra;
import br.edu.uea.unibiblioteca.model.StatusExemplar;
import br.edu.uea.unibiblioteca.repository.ExemplarRepository;
import br.edu.uea.unibiblioteca.repository.ObraRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ObraService {

    private final ObraRepository obraRepository;
    private final ExemplarRepository exemplarRepository;

    public ObraService(ObraRepository obraRepository, ExemplarRepository exemplarRepository) {
        this.obraRepository = obraRepository;
        this.exemplarRepository = exemplarRepository;
    }

    @Transactional
    public Obra cadastrarObra(String titulo, String autor, String isbn, String editora, String categoria) {
        validarCamposObrigatorios(titulo, autor, isbn, editora, categoria);
        if (obraRepository.existsByIsbn(isbn.trim())) {
            throw new RegraNegocioException("Já existe obra cadastrada com o ISBN informado: " + isbn);
        }
        Obra obra = new Obra(titulo.trim(), autor.trim(), isbn.trim(), editora.trim(), categoria.trim());
        return obraRepository.save(obra);
    }

    @Transactional
    public Obra atualizarObra(Long idObra, String titulo, String autor, String isbn, String editora, String categoria) {
        validarCamposObrigatorios(titulo, autor, isbn, editora, categoria);
        Obra obra = buscarPorId(idObra);
        String isbnNormalizado = isbn.trim();
        if (!obra.getIsbn().equalsIgnoreCase(isbnNormalizado) && obraRepository.existsByIsbn(isbnNormalizado)) {
            throw new RegraNegocioException("Já existe outra obra cadastrada com o ISBN informado: " + isbnNormalizado);
        }
        obra.setTitulo(titulo.trim());
        obra.setAutor(autor.trim());
        obra.setIsbn(isbnNormalizado);
        obra.setEditora(editora.trim());
        obra.setCategoria(categoria.trim());
        return obraRepository.save(obra);
    }

    @Transactional(readOnly = true)
    public Obra buscarPorId(Long idObra) {
        return obraRepository.findById(idObra)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Obra não encontrada com id: " + idObra));
    }

    @Transactional
    public void excluirObra(Long idObra) {
        Obra obra = buscarPorId(idObra);
        boolean possuiEmprestado = exemplarRepository.countByObraIdObraAndStatus(idObra, StatusExemplar.EMPRESTADO) > 0;
        boolean possuiReservado = exemplarRepository.countByObraIdObraAndStatus(idObra, StatusExemplar.RESERVADO) > 0;
        if (possuiEmprestado || possuiReservado) {
            throw new RegraNegocioException(
                    "Não é possível excluir a obra pois há exemplares emprestados ou reservados."
            );
        }
        obraRepository.delete(obra);
    }

    @Transactional(readOnly = true)
    public Obra buscarComExemplaresPorId(Long idObra) {
        return obraRepository.findComExemplaresByIdObra(idObra)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Obra não encontrada com id: " + idObra));
    }

    @Transactional(readOnly = true)
    public Page<Obra> pesquisarObras(Specification<Obra> specification, Pageable pageable) {
        return obraRepository.findAll(specification, pageable);
    }

    @Transactional(readOnly = true)
    public long contarExemplaresDisponiveis(Long idObra) {
        return exemplarRepository.countByObraIdObraAndStatus(idObra, StatusExemplar.DISPONIVEL);
    }

    @Transactional(readOnly = true)
    public long contarTotalExemplares(Long idObra) {
        return exemplarRepository.findByObraIdObra(idObra).size();
    }

    private void validarCamposObrigatorios(
            String titulo,
            String autor,
            String isbn,
            String editora,
            String categoria
    ) {
        if (titulo == null || titulo.isBlank()
                || autor == null || autor.isBlank()
                || isbn == null || isbn.isBlank()
                || editora == null || editora.isBlank()
                || categoria == null || categoria.isBlank()) {
            throw new ParametroInvalidoException("Título, autor, ISBN, editora e categoria são obrigatórios.");
        }
    }
}
