package com.biblioteca.servicio_principal.repository;

import com.biblioteca.servicio_principal.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibroRepository extends JpaRepository<Libro, Long> {
}
