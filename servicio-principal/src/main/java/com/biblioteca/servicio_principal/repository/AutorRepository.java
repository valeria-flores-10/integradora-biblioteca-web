package com.biblioteca.servicio_principal.repository;

import com.biblioteca.servicio_principal.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutorRepository extends JpaRepository<Autor, Long> {
}
