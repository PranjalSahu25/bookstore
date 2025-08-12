/*package com.bookstore.repository;

import com.bookstore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDateTime;
import java.util.List;
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);
    List<Order> findByOrderDateBetween(LocalDateTime start, LocalDateTime end);

} till Inventory Report: Status of books in stock, bestsellers, and low-stock items. */
package com.bookstore.repository;

import com.bookstore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserId(Long userId);

    List<Order> findByOrderDateBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);

    @Query("SELECT o.userEmail, COUNT(o.id) as orderCount FROM Order o GROUP BY o.userEmail ORDER BY orderCount DESC")
    List<Object[]> findTopUsersByOrderCount();

    @Query("SELECT o.userEmail, SUM(o.totalAmount) as totalSpent FROM Order o GROUP BY o.userEmail ORDER BY totalSpent DESC")
    List<Object[]> findTopUsersByTotalSpent();

    // ✅ Get genres of books purchased by a specific user
    @Query("SELECT DISTINCT b.genre FROM Order o JOIN o.items i JOIN Book b ON i.bookId = b.id WHERE o.userId = :userId")
    List<String> findPurchasedGenresByUser(Long userId);
}
