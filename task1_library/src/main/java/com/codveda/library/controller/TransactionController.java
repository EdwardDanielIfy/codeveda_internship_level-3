package com.codveda.library.controller;

import com.codveda.library.entity.Transaction;
import com.codveda.library.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final LibraryService service;

    @PostMapping("/borrow")
    public ResponseEntity<Transaction> borrowBook(@RequestBody Map<String,Long> body) {
        return ResponseEntity.ok(service.borrowBook(body.get("bookId"), body.get("userId")));
    }

    @PostMapping("/return/{bookId}")
    public ResponseEntity<Transaction> returnBook(@PathVariable Long bookId) {
        return ResponseEntity.ok(service.returnBook(bookId));
    }

    @GetMapping
    public List<Transaction> getAllTransactions() { return service.getAllTransactions(); }

    @GetMapping("/user/{userId}")
    public List<Transaction> getUserTransactions(@PathVariable Long userId) {
        return service.getUserTransactions(userId);
    }
}
