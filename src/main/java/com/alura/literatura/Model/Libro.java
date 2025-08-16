package com.alura.literatura.Model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String titulo;

    @OneToMany(mappedBy = "libro", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Autor> autores = new ArrayList<>();

    private String idioma;
    private double numeroDeDescargas;

    public Libro() {}

    public Libro(DatosLibros datosLibros) {
        this.titulo = datosLibros.titulo();

        if (datosLibros.autor() != null) {
            for (DatosAutor d : datosLibros.autor()) {
                Autor autor = new Autor(d);
                autor.setLibro(this);
                this.autores.add(autor);
            }
        }

        this.idioma = (datosLibros.idiomas() != null && !datosLibros.idiomas().isEmpty()) ?
                datosLibros.idiomas().get(0) : "desconocido";

        this.numeroDeDescargas = datosLibros.numeroDeDescargas();
    }

    // Getters y setters
    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public List<Autor> getAutores() { return autores; }
    public void setAutores(List<Autor> autores) { this.autores = autores; }

    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }

    public double getNumeroDeDescargas() { return numeroDeDescargas; }
    public void setNumeroDeDescargas(double numeroDeDescargas) { this.numeroDeDescargas = numeroDeDescargas; }

    @Override
    public String toString() {
        return "Título: " + titulo +
                " | Idioma: " + idioma +
                " | Descargas: " + numeroDeDescargas +
                " | Autor(es): " + autores;
    }
}
