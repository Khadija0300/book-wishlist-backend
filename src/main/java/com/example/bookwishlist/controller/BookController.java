package com.example.bookwishlist.controller;

import com.example.bookwishlist.dto.BookRequest;
import com.example.bookwishlist.model.WishlistBook;
import com.example.bookwishlist.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/books")
public class BookController {
    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public List<WishlistBook> getBooks() {
        return service.getBooks();
    }

    @PostMapping
    public WishlistBook addBook(@RequestBody BookRequest request) {
        return service.addBook(request);
    }

    @PutMapping("/{id}")
    public WishlistBook updateBook(@PathVariable Long id, @RequestBody BookRequest request) {
        return service.updateBook(id, request);
    }

    @PatchMapping("/{id}/purchased")
    public WishlistBook updatePurchaseStatus(@PathVariable Long id, @RequestBody PurchaseRequest request) {
        return service.updatePurchaseStatus(id, request.purchased());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        service.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    public record PurchaseRequest(Boolean purchased) {}
}
