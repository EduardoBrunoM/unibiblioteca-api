package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.exception.RecursoNaoEncontradoException;
import br.edu.uea.unibiblioteca.exception.RegraNegocioException;
import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.Multa;
import br.edu.uea.unibiblioteca.model.ParametroCirculacao;
import br.edu.uea.unibiblioteca.model.StatusPagamento;
import br.edu.uea.unibiblioteca.repository.MultaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MultaService {

    private final MultaRepository multaRepository;
    private final ParametroCirculacaoService parametroCirculacaoService;

    public MultaService(
            MultaRepository multaRepository,
            ParametroCirculacaoService parametroCirculacaoService
    ) {
        this.multaRepository = multaRepository;
        this.parametroCirculacaoService = parametroCirculacaoService;
    }

    @Transactional
    public Multa gerarMultaPorAtraso(Emprestimo emprestimo, long diasAtraso, LocalDateTime dataGeracao) {
        if (diasAtraso <= 0) {
            throw new RegraNegocioException("Não é possível gerar multa sem dias em atraso.");
        }
        ParametroCirculacao parametros = parametroCirculacaoService.obterParametrosVigentes();
        BigDecimal valorCalculado = parametros.getTaxaMultaDiaria()
                .multiply(BigDecimal.valueOf(diasAtraso))
                .setScale(2, RoundingMode.HALF_UP);

        Multa multa = new Multa(valorCalculado, dataGeracao, StatusPagamento.PENDENTE, emprestimo);
        return multaRepository.save(multa);
    }

    @Transactional
    public Multa baixarMulta(Long idMulta) {
        Multa multa = buscarPorId(idMulta);
        if (multa.getStatusPagamento() == StatusPagamento.PAGA) {
            throw new RegraNegocioException("Esta multa já se encontra quitada.");
        }
        multa.setStatusPagamento(StatusPagamento.PAGA);
        multa.setDataPagamento(LocalDateTime.now());
        return multaRepository.save(multa);
    }

    @Transactional(readOnly = true)
    public Multa buscarPorId(Long idMulta) {
        return multaRepository.findDetalhadaByIdMulta(idMulta)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Multa não encontrada com id: " + idMulta));
    }

    @Transactional(readOnly = true)
    public List<Multa> listarMultasDoUsuario(Long idUsuario) {
        return multaRepository.findByEmprestimoUsuarioIdUsuarioOrderByDataGeracaoDesc(idUsuario);
    }

    @Transactional(readOnly = true)
    public Page<Multa> listarMultas(Specification<Multa> specification, Pageable pageable) {
        return multaRepository.findAll(specification, pageable);
    }
}
