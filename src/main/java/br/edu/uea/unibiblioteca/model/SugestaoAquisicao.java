package br.edu.uea.unibiblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "sugestoes_aquisicao")
@Getter
@Setter
@NoArgsConstructor
public class SugestaoAquisicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sugestao")
    private Long idSugestao;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "autor", nullable = false, length = 150)
    private String autor;

    @Column(name = "editora", nullable = false, length = 120)
    private String editora;

    @Column(name = "edicao", nullable = false, length = 50)
    private String edicao;

    @Column(name = "disciplina", nullable = false, length = 120)
    private String disciplina;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusSugestao status = StatusSugestao.PENDENTE;

    @Column(name = "data_sugestao", nullable = false)
    private LocalDateTime dataSugestao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_professor", nullable = false)
    private Usuario professor;

    public SugestaoAquisicao(
            String titulo,
            String autor,
            String editora,
            String edicao,
            String disciplina,
            LocalDateTime dataSugestao,
            Usuario professor
    ) {
        this.titulo = titulo;
        this.autor = autor;
        this.editora = editora;
        this.edicao = edicao;
        this.disciplina = disciplina;
        this.status = StatusSugestao.PENDENTE;
        this.dataSugestao = dataSugestao;
        this.professor = professor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SugestaoAquisicao other)) return false;
        return idSugestao != null && Objects.equals(idSugestao, other.idSugestao);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
