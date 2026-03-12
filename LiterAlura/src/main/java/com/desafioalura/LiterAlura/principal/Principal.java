package com.desafioalura.LiterAlura.principal;

import com.desafioalura.LiterAlura.repository.IbookRepository;
import com.desafioalura.LiterAlura.servicio.ConnectionAPI;
import com.desafioalura.LiterAlura.dto.AuthorDTO;
import com.desafioalura.LiterAlura.dto.JsonDTO;

import com.desafioalura.LiterAlura.entity.Autor;
import com.desafioalura.LiterAlura.entity.Libros;
import com.desafioalura.LiterAlura.repository.IAuthorRepository;
import com.desafioalura.LiterAlura.servicio.DataConvertion;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.*;
import java.util.stream.Collectors;

public class Principal {
    private Scanner sc = new Scanner(System.in);
    private ConnectionAPI cnx = new ConnectionAPI();
    private DataConvertion dataConvertion = new DataConvertion();
    private static final String API_URL = "https://gutendex.com/books/";

    private IbookRepository bookRepository;
    private IAuthorRepository authorRepository;

    public Principal(IbookRepository bookRepository, IAuthorRepository authorRepository){
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    private int opc = -1;

    public void displayMenu(){
        while(opc != 0){
            System.out.println("\n---------- Menú ---------- ");
            System.out.println("""
                    1. Buscar libro por título
                    2. Listar libros registrados
                    3. Buscar autor por nombre
                    4. Listar autores registrados
                    5. Listar autores vivos en un determinado año
                    6. Listar libros por idioma
                    7. Top 10 libros más descargados
                    0. Salir
                    """);

            try{
                opc = Integer.parseInt(sc.nextLine());

                switch(opc){
                    case 1 -> getBook();
                    case 2 -> {
                        System.out.println("----- Libros Registrados -----\n");
                        getAllListedBooks();
                    }
                    case 3 -> getAuthorByName();
                    case 4 -> {
                        System.out.println("----- Autores Registrados -----\n");
                        getListedAuthors();
                    }
                    case 5 -> getAuthorBetweenYears();
                    case 6 -> getBooksByLanguage();
                    case 7 -> {
                        System.out.println("----- Top 10 libros más descargados -----\n");
                        getTop10Books();
                    }
                    case 0 -> System.out.println("Gracias por usar LiterAlura!\n");
                    default -> System.out.println("Opción elegida incorrecta. Elija nuevamente.\n");
                }
            }catch(NumberFormatException e){
                System.out.println("Debes seleccionar un número.");
            }
        }
    }

    private void getBook() {
        System.out.println("Escriba el nombre del libro: ");
        String bookName = sc.nextLine();

        String json = cnx.getData(API_URL + "?search=" + bookName.replace(" ", "+"));
        JsonDTO results = dataConvertion.convertData(json, JsonDTO.class);

        Optional<Libros> books = results.bookResults().stream()
                .findFirst()
                .map(Libros::new);

        if (books.isPresent()) {
            Libros libros = books.get();

            if (libros.getAutor() != null) {
                // CORRECCIÓN: Declaramos la variable 'autor' correctamente
                Autor autor = authorRepository.findByName(libros.getAutor().getName())
                        .orElseGet(() -> authorRepository.save(libros.getAutor()));

                try {
                    libros.setAutor(autor);
                    bookRepository.save(libros);
                    System.out.println(libros);
                } catch (DataIntegrityViolationException e) {
                    System.out.println("El libro ya se encuentra registrado en la base de datos.");
                }
            }
        } else {
            System.out.println("No se encontró el libro: " + bookName);
        }
    }

    private void getAllListedBooks(){
        List<Libros> libros = bookRepository.findAll();
        libros.forEach(System.out::println);
    }

    private void getAuthorByName(){
        System.out.println("Escribe el nombre del autor que deseas buscar: ");
        String authorName = sc.nextLine();

        if(isNumber(authorName)){
            System.out.println("Debes ingresar un nombre, no un número.");
        }else{
            String json = cnx.getData(API_URL + "?search=" + authorName.replace(" ", "+"));
            JsonDTO results = dataConvertion.convertData(json, JsonDTO.class);

            Optional<AuthorDTO> author = results.bookResults().stream()
                    .filter(b -> !b.authors().isEmpty())
                    .findFirst()
                    .map(a -> a.authors().get(0));

            if(author.isPresent()){
                System.out.println(author.get());
            }else{
                System.out.println("No se encontró autor con el nombre: " + authorName);
            }
        }
    }

    private boolean isNumber(String authorName) {
        try {
            Double.parseDouble(authorName);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void getListedAuthors(){
        List<Autor> autores = authorRepository.findAll();
        autores.forEach(System.out::println);
    }

    private void getAuthorBetweenYears(){
        System.out.println("Ingrese el año vivo del autor(es) que desea buscar: ");
        try{
            int year = Integer.parseInt(sc.nextLine());
            // CORRECCIÓN: Llamada al método corregido en el repositorio
            List<Autor> autores = authorRepository.findAuthorsAliveInYear(year);

            if(autores.isEmpty()){
                System.out.println("No se encontraron autores vivos durante ese año.");
            }else{
                autores.forEach(System.out::println);
            }
        }catch (NumberFormatException e){
            System.out.println("Debes ingresar un año válido.");
        }
    }

    private void getBooksByLanguage(){
        System.out.println("""
                Ingrese el idioma que desea buscar:
                es -> Español
                en -> Inglés
                fr -> Francés
                pt -> Portugués
                """);

        String language = sc.nextLine();
        List<Libros> libros = bookRepository.findBookByLanguage(language.toLowerCase());

        if(libros.isEmpty()){
            System.out.println("No se encontraron libros en ese idioma");
        }else{
            libros.forEach(System.out::println);
        }
    }

    private void getTop10Books(){
        String json = cnx.getData(API_URL);
        JsonDTO results = dataConvertion.convertData(json, JsonDTO.class);

        List<Libros> top10Libros = results.bookResults().stream()
                .map(Libros::new)
                .sorted(Comparator.comparingLong(Libros::getDownloads_count).reversed())
                .limit(10)
                .collect(Collectors.toList());

        top10Libros.forEach(b ->
                System.out.println(b.getTitle() + " : (" + b.getDownloads_count() + " descargas)")
        );
    }
}