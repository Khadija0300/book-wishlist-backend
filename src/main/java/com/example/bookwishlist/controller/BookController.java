
package com.example.bookwishlist.controller;

import com.example.bookwishlist.model.WishlistBook;
import com.example.bookwishlist.repository.WishlistBookRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@CrossOrigin
@RestController
public class BookController {

    private final WishlistBookRepository repository;

    public BookController(WishlistBookRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/books")
    public List<WishlistBook> getBooks() {
        return repository.findAll();
    }

    @PostMapping("/books")
    public WishlistBook addBook(@RequestBody WishlistBook book) {
        return repository.save(book);
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
