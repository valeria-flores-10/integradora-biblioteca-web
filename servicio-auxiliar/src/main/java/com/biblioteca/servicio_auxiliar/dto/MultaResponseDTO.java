package com.biblioteca.servicio_auxiliar.dto;

public class MultaResponseDTO {
    private String seccion;
    private int diasAtrasados;
    private double multaPorDia;
    private double multaTotal;

    public MultaResponseDTO(String seccion, int diasAtrasados, double multaPorDia, double multaTotal) {
        this.seccion = seccion;
        this.diasAtrasados = diasAtrasados;
        this.multaPorDia = multaPorDia;
        this.multaTotal = multaTotal;
    }

    public String getSeccion() {
        return seccion;
    }

    public int getDiasAtrasados() {
        return diasAtrasados;
    }

    public double getMultaPorDia() {
        return multaPorDia;
    }

    public double getMultaTotal() {
        return multaTotal;
    }
}
