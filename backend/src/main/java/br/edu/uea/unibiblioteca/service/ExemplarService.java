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

    @Transactional
    public Exemplar atualizarExemplar(
            Long idExemplar,
            String codigoEtiqueta,
            StatusExemplar status,
            Long idObra
    ) {
        Exemplar exemplar = buscarPorId(idExemplar);
        if (codigoEtiqueta != null && !codigoEtiqueta.isBlank()) {
            String novaEtiqueta = codigoEtiqueta.trim();
            if (!novaEtiqueta.equalsIgnoreCase(exemplar.getCodigoEtiqueta())
                    && exemplarRepository.existsByCodigoEtiqueta(novaEtiqueta)) {
                throw new RegraNegocioException("Já existe exemplar cadastrado com a etiqueta: " + novaEtiqueta);
            }
            exemplar.setCodigoEtiqueta(novaEtiqueta);
        }
        if (status != null) {
            exemplar.setStatus(status);
        }
        if (idObra != null && !idObra.equals(exemplar.getObra().getIdObra())) {
            exemplar.setObra(obraService.buscarPorId(idObra));
        }
        return exemplarRepository.save(exemplar);
    }

    @Transactional
    public void excluirExemplar(Long idExemplar) {
        Exemplar exemplar = buscarPorId(idExemplar);
        if (exemplar.getStatus() == StatusExemplar.EMPRESTADO || exemplar.getStatus() == StatusExemplar.RESERVADO) {
            throw new RegraNegocioException(
                    "Não é possível excluir exemplar com status " + exemplar.getStatus() + "."
            );
        }
        exemplarRepository.delete(exemplar);
    }

    @Transactional(readOnly = true)
    public Page<Exemplar> listarExemplares(Specification<Exemplar> specification, Pageable pageable) {
        return exemplarRepository.findAll(specification, pageable);
    }
}
