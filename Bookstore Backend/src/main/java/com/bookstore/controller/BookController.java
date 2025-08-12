package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin("*")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    // 📚 Get all books (public)
    @GetMapping
    public List<Book> getAll() {
        return service.getAllBooks();
    }

    // ➕ Add new book (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Book addBook(@RequestBody Book book) {
        return service.addBook(book);
    }

    // 🔄 Update book (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Book update(@PathVariable Long id, @RequestBody Book book) {
        return service.updateBook(id, book);
    }

    // ❌ Delete book by ID (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    // ❌ Delete all books (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete-all")
    public ResponseEntity<String> deleteAllBooks() {
        service.deleteAllBooks();
        return ResponseEntity.ok("All books deleted.");
    }

    // 🔍 Search by Title (public)
    @GetMapping("/search/title")
    public List<Book> searchByTitle(@RequestParam String title) {
        return service.searchByTitle(title);
    }

    // 🔍 Search by Author (public)
    @GetMapping("/search/author")
    public List<Book> searchByAuthor(@RequestParam String author) {
        return service.searchByAuthor(author);
    }

    // 🔍 Search by ISBN (public)
    @GetMapping("/search/isbn")
    public ResponseEntity<Book> searchByIsbn(@RequestParam String isbn) {
        Book book = service.searchByIsbn(isbn);
        return (book != null) ? ResponseEntity.ok(book) : ResponseEntity.notFound().build();
    }

    // 🔎 Filter by Genre (public)
    @GetMapping("/genre/{genre}")
    public List<Book> filterByGenre(@PathVariable String genre) {
        return service.filterByGenre(genre);
    }

    // 💰 Filter by Price Range (public)
    @GetMapping("/price-range")
    public List<Book> filterByPrice(@RequestParam double min, @RequestParam double max) {
        return service.filterByPriceRange(min, max);
    }

    // ✅ Show only available (stock > 0) books (public)
    @GetMapping("/available")
    public List<Book> getAvailableBooks() {
        return service.getAvailableBooks();
    }

    // ⚠️ Low Stock Alert (public)
    @GetMapping("/low-stock")
    public List<Book> lowStock(@RequestParam(defaultValue = "5") int threshold) {
        return service.lowStock(threshold);
    }

    // 📥 Bulk Import via CSV (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> importBooks(@RequestParam("file") MultipartFile file) {
        try {
            service.importBooksFromCsv(file);
            return ResponseEntity.ok("Books imported successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to import books: " + e.getMessage());
        }
    }
 // 📚 Recommend books by genre
    @GetMapping("/recommend/genre")
    public List<Book> recommendByGenre(@RequestParam String genre) {
        return service.recommendBooksByGenre(genre);
    }

    // 📚 Recommend top-selling books
    @GetMapping("/recommend/top-selling")
    public List<Book> recommendTopSellingBooks() {
        return service.recommendTopSellingBooks();
    }
 // 🔍 Advanced Search with multiple filters (public)
    @GetMapping("/search/advanced")
    public List<Book> advancedSearch(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "false") boolean availableOnly
    ) {
        return service.advancedSearch(title, author, genre, minPrice, maxPrice, availableOnly);
    }
    
 // ✅ Recommend books based on user purchase history
    @GetMapping("/recommend/history/{userId}")
    public List<Book> recommendByUserHistory(@PathVariable Long userId) {
        return service.recommendBooksByUserHistory(userId);
    }

}
