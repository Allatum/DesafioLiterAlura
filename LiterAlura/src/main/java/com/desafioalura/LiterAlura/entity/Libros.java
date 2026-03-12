package com.desafioalura.LiterAlura.entity;

import com.desafioalura.LiterAlura.dto.BookDTO;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
public class Libros {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String title;
    private String language;
    private Long downloads_count;

    @ManyToOne
    @JoinColumn(name = "id_author")
    private Autor autor;

    public Libros(BookDTO bookDTO) {
        this.title = bookDTO.title();
        this.downloads_count = bookDTO.downloads();
        // Validación para evitar errores si la lista viene vacía
        this.language = (bookDTO.languages() != null && !bookDTO.languages().isEmpty())
                ? bookDTO.languages().get(0) : "Desconocido";

        if (bookDTO.authors() != null && !bookDTO.authors().isEmpty()) {
            this.autor = new Autor(bookDTO.authors().get(0));
        }
    }

    @Override
    public String toString() {
        return "----- Libro -----" +
                "\n Título: " + title +
                "\n Autor: " + (autor != null ? autor.getName() : "Desconocido") +
                "\n Idioma: " + language +
                "\n Descargas: " + downloads_count +
                "\n-----------------";
    }
}
