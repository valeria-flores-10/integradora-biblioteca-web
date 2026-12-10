package com.biblioteca.servicio_principal.model;

import jakarta.persistence.*;

@Entity
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String seccion;
    @ManyToOne
    @JoinColumn(name = "autor_id")
    private Autor autor;

    @Transient
    private Double multaPorDia;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getSeccion() {
        return seccion;
    }

    public void setSeccion(String seccion) {
        this.seccion = seccion;
    }

    public Autor getAutor() {
        return autor;
    }

    public void setAutor(Autor autor) {
        this.autor = autor;
    }

    public Double getMultaPorDia() {
        return multaPorDia;
    }

    public void setMultaPorDia(Double multaPorDia) {
        this.multaPorDia = multaPorDia;
    }
}
