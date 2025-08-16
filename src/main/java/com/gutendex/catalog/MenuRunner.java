package com.gutendex.catalog;

import com.gutendex.catalog.service.CatalogService;
import com.gutendex.catalog.entity.Author;
import com.gutendex.catalog.entity.Book;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class MenuRunner implements CommandLineRunner {

    private final CatalogService service;

    public MenuRunner(CatalogService service) {
        this.service = service;
    }

    @Override
    public void run(String... args) {
        showMenu();
    }

    private void showMenu() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Catálogo Gutendex ===");
            System.out.println("1) Buscar libro por título (API)");
            System.out.println("2) Listar todos los libros");
            System.out.println("3) Listar autores");
            System.out.println("4) Listar autores vivos en un año");
            System.out.println("5) Cantidad de libros por idioma (en/es)");
            System.out.println("6) Top 10 libros más descargados");
            System.out.println("0) Salir");
            System.out.print("Opción: ");
            String opt = sc.nextLine().trim();

            try {
                switch (opt) {
                    case "1" -> {
                        System.out.print("Título a buscar: ");
                        String title = sc.nextLine();
                        Optional<Book> saved = service.searchAndSaveFirstByTitle(title);
                        if (saved.isPresent()) {
                            System.out.println("Guardado: " + saved.get());
                        } else {
                            System.out.println("No se encontró resultado para: " + title);
                        }
                    }
                    case "2" -> service.listBooks()
                            .forEach(b -> System.out.println(" - " + b));
                    case "3" -> service.listAuthors()
                            .forEach(a -> System.out.println(" - " + a));
                    case "4" -> {
                        System.out.print("Año (ej. 1900): ");
                        int year = Integer.parseInt(sc.nextLine().trim());
                        List<Author> alive = service.listAuthorsAliveIn(year);
                        if (alive.isEmpty()) System.out.println("Sin autores vivos en " + year);
                        else alive.forEach(a -> System.out.println(" - " + a));
                    }
                    case "5" -> {
                        long en = service.countBooksByLanguage("en");
                        long es = service.countBooksByLanguage("es");
                        System.out.printf("Libros en inglés (en): %d%n", en);
                        System.out.printf("Libros en español (es): %d%n", es);
                    }
                    case "6" -> service.top10ByDownloads()
                            .forEach(b -> System.out.println(" - " + b.getTitle() + " | " + b.getDownloadCount()));
                    case "0" -> {
                        System.out.println("¡Hasta luego!");
                        return;
                    }
                    default -> System.out.println("Opción inválida.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
}
