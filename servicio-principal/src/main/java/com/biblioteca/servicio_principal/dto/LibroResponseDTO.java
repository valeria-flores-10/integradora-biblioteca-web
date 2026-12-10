package com.biblioteca.servicio_principal.dto;

public class LibroResponseDTO {
    private Long id;
    private String titulo;
    private String seccion;
    private String autorNombre;
    private Double multaPorDia;

    public LibroResponseDTO(Long id, String titulo, String seccion, String autorNombre, Double multaPorDia) {
        this.id = id;
        this.titulo = titulo;
        this.seccion = seccion;
        this.autorNombre = autorNombre;
        this.multaPorDia = multaPorDia;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getSeccion() { return seccion; }
    public String getAutorNombre() { return autorNombre; }
    public Double getMultaPorDia() { return multaPorDia; }
}
