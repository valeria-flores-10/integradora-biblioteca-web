package com.biblioteca.servicio_auxiliar.controller;


import com.biblioteca.servicio_auxiliar.dto.MultaResponseDTO;
import com.biblioteca.servicio_auxiliar.service.MultaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MultaController {

    private final MultaService service;

    public MultaController(MultaService service){
        this.service = service;
    }

    @GetMapping("/multas")
    public MultaResponseDTO obtenerMulta(@RequestParam String seccion, @RequestParam(defaultValue = "1") int dias){
        return service.calcularMulta(seccion,dias);
    }
}
