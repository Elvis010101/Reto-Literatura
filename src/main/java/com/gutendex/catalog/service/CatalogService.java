package com.gutendex.catalog.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gutendex.catalog.client.GutendexClient;
import com.gutendex.catalog.dto.AuthorDTO;
import com.gutendex.catalog.dto.BookDTO;
import com.gutendex.catalog.dto.GutendexResponse;
import com.gutendex.catalog.entity.Author;
import com.gutendex.catalog.entity.Book;
import com.gutendex.catalog.repository.AuthorRepository;
import com.gutendex.catalog.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class CatalogService {

    private final AuthorRepository authorRepo;
    private final BookRepository bookRepo;
    private final GutendexClient client;

    public CatalogService(AuthorRepository authorRepo, BookRepository bookRepo) {
        this.authorRepo = authorRepo;
        this.bookRepo = bookRepo;
        ObjectMapper mapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this.client = new GutendexClient(mapper);
    }

    @Transactional
    public Optional<Book> searchAndSaveFirstByTitle(String title) {
        try {
            GutendexResponse response = client.searchByTitle(title);
            if (response.getResults() == null || response.getResults().isEmpty()) {
                return Optional.empty();
            }
            BookDTO first = response.getResults().get(0);

            // Tomar primer idioma
            String lang = (first.getLanguages() != null && !first.getLanguages().isEmpty())
                    ? first.getLanguages().get(0)
                    : "unknown";

            // Tomar primer autor
            Author author = null;
            if (first.getAuthors() != null && !first.getAuthors().isEmpty()) {
                AuthorDTO a = first.getAuthors().get(0);
                author = authorRepo.findByNameIgnoreCase(a.getName())
                        .orElseGet(() -> authorRepo.save(new Author(a.getName(), a.getBirthYear(), a.getDeathYear())));
            } else {
                author = authorRepo.findByNameIgnoreCase("Desconocido")
                        .orElseGet(() -> authorRepo.save(new Author("Desconocido", null, null)));
            }

            Book book = new Book(first.getTitle(), lang, first.getDownloadCount(), author);
            book = bookRepo.save(book);
            return Optional.of(book);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Fallo al consultar/guardar: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public List<Book> listBooks() {
        return bookRepo.findAll().stream()
                .sorted(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Author> listAuthors() {
        return authorRepo.findAll().stream()
                .sorted(Comparator.comparing(Author::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Author> listAuthorsAliveIn(int year) {
        return authorRepo.findAliveInYear(year);
    }

    @Transactional(readOnly = true)
    public long countBooksByLanguage(String language) {
        return bookRepo.countByLanguageIgnoreCase(language);
    }

    @Transactional(readOnly = true)
    public List<Book> top10ByDownloads() {
        return bookRepo.findTop10ByOrderByDownloadCountDesc();
    }
}
