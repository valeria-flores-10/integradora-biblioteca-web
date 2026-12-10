package com.biblioteca.servicio_principal.controller;

import com.biblioteca.servicio_principal.dto.LibroRequestDTO;
import com.biblioteca.servicio_principal.dto.LibroResponseDTO;
import com.biblioteca.servicio_principal.model.Autor;
import com.biblioteca.servicio_principal.model.Libro;
import com.biblioteca.servicio_principal.service.BibliotecaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BibliotecaController {

    private final BibliotecaService service;

    public BibliotecaController(BibliotecaService service) {
        this.service = service;
    }

    @GetMapping("/libros")
    public List<LibroResponseDTO> getAll() {
        return service.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/libros/{id}")
    public LibroResponseDTO getById(@PathVariable Long id) {
        return toResponse(service.findById(id));
    }

    @GetMapping("/autores")
    public List<Autor> getAutores() {
        return service.findAllAutores();
    }

    @GetMapping("/autores/{id}/libros")
    public List<LibroResponseDTO> getLibrosByAutor(@PathVariable Long id) {
        return service.findByAutorId(id).stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping("/libros")
    public ResponseEntity<?> create(@RequestBody LibroRequestDTO
                                                request) {
        if (request.getTitulo() == null || request.getTitulo().isBlank() ||
                request.getSeccion() == null || request.getSeccion().isBlank() ||
                request.getAutorId() == null) {
            return ResponseEntity.badRequest().body("Faltan datos obligatorios");
        }
        Libro libro = new Libro();
        libro.setTitulo(request.getTitulo());
        libro.setSeccion(request.getSeccion());

        Libro guardado = service.save(libro, request.getAutorId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(guardado));
    }

    private LibroResponseDTO toResponse(Libro libro) {
        String nombreAutor = (libro.getAutor() != null) ? libro.getAutor().getNombre() : "Sin autor";
        return new LibroResponseDTO(libro.getId(), libro.getTitulo(), libro.getSeccion(), nombreAutor, libro.getMultaPorDia());
    }
}
