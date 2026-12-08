package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.exception.ParametroInvalidoException;
import br.edu.uea.unibiblioteca.exception.RecursoNaoEncontradoException;
import br.edu.uea.unibiblioteca.exception.RegraNegocioException;
import br.edu.uea.unibiblioteca.model.Exemplar;
import br.edu.uea.unibiblioteca.model.Obra;
import br.edu.uea.unibiblioteca.model.StatusExemplar;
import br.edu.uea.unibiblioteca.repository.ExemplarRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExemplarService {

    private final ExemplarRepository exemplarRepository;
    private final ObraService obraService;

    public ExemplarService(ExemplarRepository exemplarRepository, ObraService obraService) {
        this.exemplarRepository = exemplarRepository;
        this.obraService = obraService;
    }

    @Transactional
    public Exemplar cadastrarExemplar(Long idObra, String codigoEtiqueta) {
        if (idObra == null || codigoEtiqueta == null || codigoEtiqueta.isBlank()) {
            throw new ParametroInvalidoException("O identificador da obra e o código de etiqueta são obrigatórios.");
        }
        String etiquetaNormalizada = codigoEtiqueta.trim();
        if (exemplarRepository.existsByCodigoEtiqueta(etiquetaNormalizada)) {
            throw new RegraNegocioException("Já existe exemplar cadastrado com a etiqueta: " + etiquetaNormalizada);
        }
        Obra obra = obraService.buscarPorId(idObra);
        Exemplar exemplar = new Exemplar(etiquetaNormalizada, StatusExemplar.DISPONIVEL, obra);
        return exemplarRepository.save(exemplar);
    }

    @Transactional(readOnly = true)
    public Exemplar buscarPorId(Long idExemplar) {
        return exemplarRepository.findDetalhadoByIdExemplar(idExemplar)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Exemplar não encontrado com id: " + idExemplar));
    }

    @Transactional(readOnly = true)
    public Exemplar buscarPorCodigoEtiqueta(String codigoEtiqueta) {
        return exemplarRepository.findByCodigoEtiqueta(codigoEtiqueta)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Exemplar não encontrado com etiqueta: " + codigoEtiqueta
                ));
    }

    @Transactional(readOnly = true)
    public Page<Exemplar> listarExemplares(Specification<Exemplar> specification, Pageable pageable) {
        return exemplarRepository.findAll(specification, pageable);
    }
}
