package br.edu.uea.unibiblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "parametros_circulacao")
@Getter
@Setter
@NoArgsConstructor
public class ParametroCirculacao {

    public static final Long ID_PADRAO = 1L;

    @Id
    @Column(name = "id_parametro")
    private Long idParametro = ID_PADRAO;

    @Column(name = "taxa_multa_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal taxaMultaDiaria = new BigDecimal("2.00");

    @Column(name = "prazo_dias_aluno", nullable = false)
    private Integer prazoDiasAluno = 14;

    @Column(name = "limite_obras_aluno", nullable = false)
    private Integer limiteObrasAluno = 3;

    @Column(name = "prazo_dias_professor", nullable = false)
    private Integer prazoDiasProfessor = 30;

    @Column(name = "limite_obras_professor", nullable = false)
    private Integer limiteObrasProfessor = 5;

    @Column(name = "prazo_renovacao_dias", nullable = false)
    private Integer prazoRenovacaoDias = 7;

    @Column(name = "limite_max_renovacoes", nullable = false)
    private Integer limiteMaxRenovacoes = 3;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm = LocalDateTime.now();

    public static ParametroCirculacao criarPadrao() {
        ParametroCirculacao padrao = new ParametroCirculacao();
        padrao.setIdParametro(ID_PADRAO);
        padrao.setTaxaMultaDiaria(new BigDecimal("2.00"));
        padrao.setPrazoDiasAluno(14);
        padrao.setLimiteObrasAluno(3);
        padrao.setPrazoDiasProfessor(30);
        padrao.setLimiteObrasProfessor(5);
        padrao.setPrazoRenovacaoDias(7);
        padrao.setLimiteMaxRenovacoes(3);
        padrao.setAtualizadoEm(LocalDateTime.now());
        return padrao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ParametroCirculacao other)) return false;
        return idParametro != null && Objects.equals(idParametro, other.idParametro);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
