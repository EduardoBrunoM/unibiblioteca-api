package br.edu.uea.unibiblioteca.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "obras")
@Getter
@Setter
@NoArgsConstructor
public class Obra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_obra")
    private Long idObra;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "autor", nullable = false, length = 150)
    private String autor;

    @Column(name = "isbn", nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(name = "editora", nullable = false, length = 120)
    private String editora;

    @Column(name = "categoria", nullable = false, length = 80)
    private String categoria;

    @OneToMany(mappedBy = "obra", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Exemplar> exemplares = new ArrayList<>();

    @OneToMany(mappedBy = "obra", fetch = FetchType.LAZY)
    private List<Reserva> reservas = new ArrayList<>();

    public Obra(String titulo, String autor, String isbn, String editora, String categoria) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.editora = editora;
        this.categoria = categoria;
    }

    public void adicionarExemplar(Exemplar exemplar) {
        exemplares.add(exemplar);
        exemplar.setObra(this);
    }

    public void removerExemplar(Exemplar exemplar) {
        exemplares.remove(exemplar);
        exemplar.setObra(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Obra other)) return false;
        return idObra != null && Objects.equals(idObra, other.idObra);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
