package com.codveda.library.service;

import com.codveda.library.entity.*;
import com.codveda.library.exception.LibraryException;
import com.codveda.library.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LibraryService {

    private final BookRepository bookRepo;
    private final UserRepository userRepo;
    private final TransactionRepository txRepo;

    // ── Books ─────────────────────────────────────────────────────────

    public Book addBook(String title, String author, String isbn) {
        if (bookRepo.existsByIsbn(isbn)) {
            throw new LibraryException("Book with ISBN " + isbn + " already exists.");
        }
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setAvailable(true);
        return bookRepo.save(book);
    }

    public List<Book> getAllBooks()        { return bookRepo.findAll(); }
    public List<Book> getAvailableBooks() { return bookRepo.findByAvailableTrue(); }

    public Book getBook(Long id) {
        return bookRepo.findById(id)
                .orElseThrow(() -> new LibraryException("Book not found: " + id));
    }

    public Book updateBook(Long id, String title, String author) {
        Book book = getBook(id);
        book.setTitle(title);
        book.setAuthor(author);
        return bookRepo.save(book);
    }

    public void deleteBook(Long id) {
        if (!bookRepo.existsById(id)) throw new LibraryException("Book not found: " + id);
        bookRepo.deleteById(id);
    }

    // ── Users ─────────────────────────────────────────────────────────

    public User addUser(String name, String email) {
        if (userRepo.existsByEmail(email)) {
            throw new LibraryException("User with email " + email + " already exists.");
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        return userRepo.save(user);
    }

    public List<User> getAllUsers() { return userRepo.findAll(); }

    public User getUser(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new LibraryException("User not found: " + id));
    }

    // ── Transactions ──────────────────────────────────────────────────

    @Transactional
    public Transaction borrowBook(Long bookId, Long userId) {
        Book book = getBook(bookId);
        User user = getUser(userId);

        if (!book.isAvailable()) {
            throw new LibraryException("Book '" + book.getTitle() + "' is not available.");
        }

        book.setAvailable(false);
        bookRepo.save(book);

        Transaction tx = new Transaction();
        tx.setBook(book);
        tx.setUser(user);
        tx.setBorrowedAt(LocalDateTime.now());
        tx.setStatus("BORROWED");
        return txRepo.save(tx);
    }

    @Transactional
    public Transaction returnBook(Long bookId) {
        Book book = getBook(bookId);
        Transaction tx = txRepo.findByBookIdAndStatus(bookId, "BORROWED")
                .orElseThrow(() -> new LibraryException("No active borrow record for this book."));

        book.setAvailable(true);
        bookRepo.save(book);

        tx.setReturnedAt(LocalDateTime.now());
        tx.setStatus("RETURNED");
        return txRepo.save(tx);
    }

    public List<Transaction> getUserTransactions(Long userId) {
        getUser(userId);
        return txRepo.findByUserId(userId);
    }

    public List<Transaction> getAllTransactions() { return txRepo.findAll(); }
}
