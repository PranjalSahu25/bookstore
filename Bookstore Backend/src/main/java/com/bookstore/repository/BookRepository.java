package com.bookstore.repository;

import com.bookstore.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Search
    List<Book> findByTitleContainingIgnoreCase(String title);
    List<Book> findByAuthorContainingIgnoreCase(String author);
    Optional<Book> findByIsbn(String isbn);

    // Filter
    List<Book> findByGenre(String genre);

    @Query("SELECT b FROM Book b WHERE b.price BETWEEN :min AND :max")
    List<Book> filterByPriceRange(double min, double max);

    @Query("SELECT b FROM Book b WHERE b.stock > 0")
    List<Book> findAvailableBooks();

    // Optional: Low stock alert (already done earlier)
    List<Book> findByStockLessThan(int threshold);
 // Top 5 best-selling books (simulate with lowest stock if sales data not available)
    @Query("SELECT b FROM Book b ORDER BY b.stock ASC")
    List<Book> findTopSellingBooks();

    List<Book> findByGenreIn(List<String> genres);

}
