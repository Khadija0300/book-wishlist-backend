package com.example.bookwishlist.service;

import com.example.bookwishlist.dto.BookRequest;
import com.example.bookwishlist.model.WishlistBook;
import com.example.bookwishlist.repository.WishlistBookRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
public class BookService {
    private static final Set<String> PRIORITIES = Set.of("Hoch", "Mittel", "Niedrig");
    private final WishlistBookRepository repository;

    public BookService(WishlistBookRepository repository) {
        this.repository = repository;
    }

    public List<WishlistBook> getBooks() {
        return repository.findAll();
    }

    @Transactional
    public WishlistBook addBook(BookRequest request) {
        WishlistBook book = new WishlistBook();
        apply(book, request);
        return repository.save(book);
    }

    @Transactional
    public WishlistBook updateBook(Long id, BookRequest request) {
        WishlistBook book = findBook(id);
        apply(book, request);
        return repository.save(book);
    }

    @Transactional
    public WishlistBook updatePurchaseStatus(Long id, Boolean purchased) {
        if (purchased == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kaufstatus fehlt");
        }
        WishlistBook book = findBook(id);
        book.setPurchased(purchased);
        return repository.save(book);
    }

    @Transactional
    public void deleteBook(Long id) {
        repository.delete(findBook(id));
    }

    private WishlistBook findBook(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Buch nicht gefunden"));
    }

    private void apply(WishlistBook book, BookRequest request) {
        String title = required(request.title(), "Buchtitel");
        String author = required(request.author(), "Autor");
        String genre = optional(request.genre(), "Genre");
        String priority = request.priority() == null || request.priority().isBlank()
                ? "Mittel" : request.priority().trim();
        if (!PRIORITIES.contains(priority)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ungültige Priorität");
        }
        book.setTitle(title);
        book.setAuthor(author);
        book.setGenre(genre);
        book.setPriority(priority);
        if (request.purchased() != null) {
            book.setPurchased(request.purchased());
        }
    }

    private String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " fehlt");
        }
        return optional(value, label);
    }

    private String optional(String value, String label) {
        String result = value == null ? "" : value.trim();
        if (result.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " ist zu lang");
        }
        return result;
    }
}
