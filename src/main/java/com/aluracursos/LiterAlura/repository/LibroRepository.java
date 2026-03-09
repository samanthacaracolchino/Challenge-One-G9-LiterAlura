package com.aluracursos.LiterAlura.repository;

import com.aluracursos.LiterAlura.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    @Query("SELECT l FROM Libro l WHERE LOWER(l.idiomas) LIKE LOWER(CONCAT('%', :idioma, '%'))")
    List<Libro> buscarPorIdioma(@Param("idioma") String idioma);

    List<Libro> findTop5ByOrderByNumeroDeDescargasDesc();

}
