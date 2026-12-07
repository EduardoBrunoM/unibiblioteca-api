package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.exception.ParametroInvalidoException;
import br.edu.uea.unibiblioteca.model.ParametroCirculacao;
import br.edu.uea.unibiblioteca.model.TipoUsuario;
import br.edu.uea.unibiblioteca.repository.ParametroCirculacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class ParametroCirculacaoService {

    private final ParametroCirculacaoRepository parametroRepository;

    public ParametroCirculacaoService(ParametroCirculacaoRepository parametroRepository) {
        this.parametroRepository = parametroRepository;
    }

    @Transactional(readOnly = true)
    public ParametroCirculacao obterParametrosVigentes() {
        return parametroRepository.findById(ParametroCirculacao.ID_PADRAO)
                .orElseGet(ParametroCirculacao::criarPadrao);
    }

    @Transactional
    public ParametroCirculacao atualizarParametros(
            BigDecimal taxaMultaDiaria,
            Integer prazoDiasAluno,
            Integer limiteObrasAluno,
            Integer prazoDiasProfessor,
            Integer limiteObrasProfessor,
            Integer prazoRenovacaoDias,
            Integer limiteMaxRenovacoes
    ) {
        if (taxaMultaDiaria == null || taxaMultaDiaria.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ParametroInvalidoException("A taxa de multa diária deve ser maior que zero.");
        }
        validarPositivo(prazoDiasAluno, "O prazo de empréstimo do aluno deve ser maior que zero.");
        validarPositivo(limiteObrasAluno, "O limite de obras simultâneas do aluno deve ser maior que zero.");
        validarPositivo(prazoDiasProfessor, "O prazo de empréstimo do professor deve ser maior que zero.");
        validarPositivo(limiteObrasProfessor, "O limite de obras simultâneas do professor deve ser maior que zero.");
        validarPositivo(prazoRenovacaoDias, "O prazo de renovação em dias deve ser maior que zero.");
        if (limiteMaxRenovacoes == null || limiteMaxRenovacoes < 0) {
            throw new ParametroInvalidoException("O limite máximo de renovações não pode ser negativo.");
        }

        ParametroCirculacao parametro = parametroRepository.findById(ParametroCirculacao.ID_PADRAO)
                .orElseGet(ParametroCirculacao::criarPadrao);

        parametro.setTaxaMultaDiaria(taxaMultaDiaria.setScale(2, RoundingMode.HALF_UP));
        parametro.setPrazoDiasAluno(prazoDiasAluno);
        parametro.setLimiteObrasAluno(limiteObrasAluno);
        parametro.setPrazoDiasProfessor(prazoDiasProfessor);
        parametro.setLimiteObrasProfessor(limiteObrasProfessor);
        parametro.setPrazoRenovacaoDias(prazoRenovacaoDias);
        parametro.setLimiteMaxRenovacoes(limiteMaxRenovacoes);
        parametro.setAtualizadoEm(LocalDateTime.now());

        return parametroRepository.save(parametro);
    }

    @Transactional(readOnly = true)
    public int obterPrazoDiasPorPerfil(TipoUsuario tipoUsuario) {
        ParametroCirculacao parametros = obterParametrosVigentes();
        if (tipoUsuario == TipoUsuario.PROFESSOR) {
            return parametros.getPrazoDiasProfessor();
        }
        return parametros.getPrazoDiasAluno();
    }

    @Transactional(readOnly = true)
    public int obterLimiteSimultaneoPorPerfil(TipoUsuario tipoUsuario) {
        ParametroCirculacao parametros = obterParametrosVigentes();
        if (tipoUsuario == TipoUsuario.PROFESSOR) {
            return parametros.getLimiteObrasProfessor();
        }
        return parametros.getLimiteObrasAluno();
    }

    private void validarPositivo(Integer valor, String mensagemErro) {
        if (valor == null || valor <= 0) {
            throw new ParametroInvalidoException(mensagemErro);
        }
    }
}
