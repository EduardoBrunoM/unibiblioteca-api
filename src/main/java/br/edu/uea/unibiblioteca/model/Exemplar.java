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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "exemplares")
@Getter
@Setter
@NoArgsConstructor
public class Exemplar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_exemplar")
    private Long idExemplar;

    @Column(name = "codigo_etiqueta", nullable = false, unique = true, length = 50)
    private String codigoEtiqueta;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusExemplar status = StatusExemplar.DISPONIVEL;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_obra", nullable = false)
    private Obra obra;

    @OneToMany(mappedBy = "exemplar", fetch = FetchType.LAZY)
    private List<Emprestimo> emprestimos = new ArrayList<>();

    public Exemplar(String codigoEtiqueta, StatusExemplar status, Obra obra) {
        this.codigoEtiqueta = codigoEtiqueta;
        this.status = status;
        this.obra = obra;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Exemplar other)) return false;
        return idExemplar != null && Objects.equals(idExemplar, other.idExemplar);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
