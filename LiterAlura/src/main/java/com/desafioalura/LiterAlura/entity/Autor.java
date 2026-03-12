package com.desafioalura.LiterAlura.entity;

import com.desafioalura.LiterAlura.dto.AuthorDTO;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "authors")
@Data
@NoArgsConstructor
public class Autor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;
    private Integer birthYear;
    private Integer deathYear;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Libros> libros;

    public Autor(AuthorDTO authorDTO) {
        this.name = authorDTO.authorName();
        this.birthYear = authorDTO.birthYear();
        this.deathYear = authorDTO.deathYear();
    }

    @Override
    public String toString() {
        return "Autor: " + name +
                " | Nacimiento: " + birthYear +
                " | Fallecimiento: " + (deathYear != null ? deathYear : "N/A");
    }
}
