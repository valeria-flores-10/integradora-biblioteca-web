package com.biblioteca.servicio_principal.service;

import com.biblioteca.servicio_principal.exception.ResourceNotFoundException;
import com.biblioteca.servicio_principal.model.Autor;
import com.biblioteca.servicio_principal.model.Libro;
import com.biblioteca.servicio_principal.repository.AutorRepository;
import com.biblioteca.servicio_principal.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class BibliotecaService {

    private final LibroRepository repo;
    private final AutorRepository repoAutor;
    private final RestClient restClient = RestClient.create();


    @Value("${app.auxiliar.url}")
    private String auxiliarUrl;

    public BibliotecaService(LibroRepository repo, AutorRepository repoAutor) {
        this.repo = repo;
        this.repoAutor = repoAutor;
    }

    public List<Libro> findAll() {
        List<Libro> libros = repo.findAll();
        for (Libro libro : libros) {
            libro.setMultaPorDia(consultarMulta(libro.getSeccion()));
        }
        return libros;
    }

    public Libro findById(Long id) {
        Libro libro = repo.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Libro not found with id " + id)
        );
        libro.setMultaPorDia(consultarMulta(libro.getSeccion()));
        return libro;
    }

    public List<Libro> findByAutorId(Long autorId) {
        Autor autor = repoAutor.findById(autorId).orElseThrow(
                () -> new ResourceNotFoundException("Autor not found with id " + autorId)
        );
        List<Libro> libros = autor.getLibros();
        for (Libro libro : libros) {
            libro.setMultaPorDia(consultarMulta(libro.getSeccion()));
        }
        return libros;
    }

    public List<Autor> findAllAutores() {
        return repoAutor.findAll();
    }

    public Libro save(Libro libro, Long autorId) {
        Autor autor = repoAutor.findById(autorId).orElseThrow(
                () -> new ResourceNotFoundException("Autor not found with id " + autorId)
        );
        libro.setAutor(autor);
        Libro guardado = repo.save(libro);
        guardado.setMultaPorDia(consultarMulta(guardado.getSeccion()));
        return guardado;
    }

    private Double consultarMulta(String seccion) {
        try {
            String url = auxiliarUrl + "/api/multas?seccion=" + seccion + "&dias=1";
            Map respuesta = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(Map.class);
            if (respuesta != null && respuesta.get("multaPorDia") != null) {
                return Double.valueOf(respuesta.get("multaPorDia").toString());
            }
        } catch (Exception e) {
            System.out.println("Auxiliar no disponible: " + e.getMessage());
        }
        return null;
    }

}
