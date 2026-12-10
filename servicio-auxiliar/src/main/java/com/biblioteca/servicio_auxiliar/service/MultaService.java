package com.biblioteca.servicio_auxiliar.service;

import com.biblioteca.servicio_auxiliar.dto.MultaResponseDTO;
import org.springframework.stereotype.Service;

@Service
public class MultaService {

    public MultaResponseDTO calcularMulta(String seccion, int dias){
        double multaPorDia = 5.0;

        if(seccion.equalsIgnoreCase("Infantil")){
            multaPorDia = 3.0;
        }else if (seccion.equalsIgnoreCase("Referencia")){
            multaPorDia = 10.0;
        }

        double multaTotal = multaPorDia * dias;
        return new MultaResponseDTO(seccion, dias, multaPorDia, multaTotal);
    }
}
