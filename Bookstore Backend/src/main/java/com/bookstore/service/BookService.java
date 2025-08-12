package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final BookRepository bookRepo;
    private final OrderRepository orderRepository;

    public BookService(BookRepository bookRepo, OrderRepository orderRepository) {
        this.bookRepo = bookRepo;
       this.orderRepository = orderRepository;
    }

    // ✅ Get all books
    public List<Book> getAllBooks() {
        return bookRepo.findAll();
    }

    // ✅ Add new book
    public Book addBook(Book book) {
        return bookRepo.save(book);
    }

    // ✅ Update book
    public Book updateBook(Long id, Book updated) {
        Book book = bookRepo.findById(id).orElseThrow();
        book.setTitle(updated.getTitle());
        book.setAuthor(updated.getAuthor());
        book.setGenre(updated.getGenre());
        book.setPrice(updated.getPrice());
        book.setStock(updated.getStock());
        book.setIsbn(updated.getIsbn());
        book.setPublisher(updated.getPublisher()); // ✅ Include publisher in update
        return bookRepo.save(book);
    }

    // ✅ Delete by ID
    public void deleteBook(Long id) {
        bookRepo.deleteById(id);
    }

    // ✅ Delete all
    public void deleteAllBooks() {
        bookRepo.deleteAll();
    }

    // 🔍 Search by title
    public List<Book> searchByTitle(String title) {
        return bookRepo.findByTitleContainingIgnoreCase(title);
    }

    // 🔍 Search by author
    public List<Book> searchByAuthor(String author) {
        return bookRepo.findByAuthorContainingIgnoreCase(author);
    }

    // 🔍 Search by ISBN
    public Book searchByIsbn(String isbn) {
        Optional<Book> optional = bookRepo.findByIsbn(isbn);
        return optional.orElse(null);
    }

    // 🔎 Filter by genre
    public List<Book> filterByGenre(String genre) {
        return bookRepo.findByGenre(genre);
    }

    // 🔎 Filter by price range
    public List<Book> filterByPriceRange(double min, double max) {
        return bookRepo.findAll().stream()
                .filter(book -> book.getPrice() >= min && book.getPrice() <= max)
                .collect(Collectors.toList());
    }

    // 🔎 Filter available books (stock > 0)
    public List<Book> getAvailableBooks() {
        return bookRepo.findAll().stream()
                .filter(book -> book.getStock() > 0)
                .collect(Collectors.toList());
    }

    // ⚠️ Low stock alert
    public List<Book> lowStock(int threshold) {
        return bookRepo.findAll().stream()
                .filter(book -> book.getStock() <= threshold)
                .collect(Collectors.toList());
    }

    // 📥 Import books from CSV (Now includes publisher ✅)
    public void importBooksFromCsv(MultipartFile file) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) { // Skip header
                    first = false;
                    continue;
                }
                String[] data = line.split(",");
                if (data.length >= 7) { // ✅ Expecting 7 columns
                    Book book = new Book();
                    book.setTitle(data[0].trim());
                    book.setAuthor(data[1].trim());
                    book.setGenre(data[2].trim());
                    book.setIsbn(data[3].trim());
                    book.setPrice(Double.parseDouble(data[4].trim()));
                    book.setStock(Integer.parseInt(data[5].trim()));
                    book.setPublisher(data[6].trim()); // ✅ Read publisher
                    bookRepo.save(book);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse CSV file: " + e.getMessage());
        }
    }
 // 📚 Recommend books by Genre (top 5 in same genre with stock > 0)
    public List<Book> recommendBooksByGenre(String genre) {
        return bookRepo.findByGenre(genre).stream()
                .filter(book -> book.getStock() > 0)
                .limit(5)
                .collect(Collectors.toList());
    }

    // 📚 Recommend Top Selling Books (top 5 based on stock sold out)
    public List<Book> recommendTopSellingBooks() {
        return bookRepo.findTopSellingBooks();
    }
 // 🔍 Advanced Search Logic
    public List<Book> advancedSearch(String title, String author, String genre,
                                     Double minPrice, Double maxPrice, boolean availableOnly) {
        return bookRepo.findAll().stream()
                .filter(book -> (title == null || book.getTitle().toLowerCase().contains(title.toLowerCase())))
                .filter(book -> (author == null || book.getAuthor().toLowerCase().contains(author.toLowerCase())))
                .filter(book -> (genre == null || book.getGenre().equalsIgnoreCase(genre)))
                .filter(book -> (minPrice == null || book.getPrice() >= minPrice))
                .filter(book -> (maxPrice == null || book.getPrice() <= maxPrice))
                .filter(book -> (!availableOnly || book.getStock() > 0))
                .collect(Collectors.toList());
    }
 // ✅ Personalized Recommendations based on user's past purchases
    public List<Book> recommendBooksByUserHistory(Long userId) {
        List<String> genres = orderRepository.findPurchasedGenresByUser(userId);

        if (genres.isEmpty()) return List.of(); // No history

        return bookRepo.findByGenreIn(genres).stream()
                .filter(book -> book.getStock() > 0)
                .limit(10)
                .collect(Collectors.toList());
    }

}
