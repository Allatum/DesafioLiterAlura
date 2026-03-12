package com.desafioalura.LiterAlura.repository;

import com.desafioalura.LiterAlura.entity.Libros;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IbookRepository extends JpaRepository<Libros,Long> {
    List<Libros> findBookByLanguage(String language);
}
