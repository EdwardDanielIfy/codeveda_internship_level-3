package com.codveda.library.controller;

import com.codveda.library.entity.Book;
import com.codveda.library.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final LibraryService service;

    @PostMapping
    public ResponseEntity<Book> addBook(@RequestBody Map<String,String> body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addBook(body.get("title"), body.get("author"), body.get("isbn")));
    }

    @GetMapping
    public List<Book> getAllBooks() { return service.getAllBooks(); }

    @GetMapping("/available")
    public List<Book> getAvailableBooks() { return service.getAvailableBooks(); }

    @GetMapping("/{id}")
    public Book getBook(@PathVariable Long id) { return service.getBook(id); }

    @PutMapping("/{id}")
    public Book updateBook(@PathVariable Long id, @RequestBody Map<String,String> body) {
        return service.updateBook(id, body.get("title"), body.get("author"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String,String>> deleteBook(@PathVariable Long id) {
        service.deleteBook(id);
        return ResponseEntity.ok(Map.of("message", "Book deleted successfully."));
    }
}
