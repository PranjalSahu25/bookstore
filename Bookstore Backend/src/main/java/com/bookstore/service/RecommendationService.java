package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.model.Review;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final BookRepository bookRepo;
    private final ReviewRepository reviewRepo;

    public RecommendationService(BookRepository bookRepo, ReviewRepository reviewRepo) {
        this.bookRepo = bookRepo;
        this.reviewRepo = reviewRepo;
    }

    // 🔍 Search by keyword (title, author, ISBN)
    public List<Book> searchBooks(String keyword) {
        return bookRepo.findAll().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                             b.getAuthor().toLowerCase().contains(keyword.toLowerCase()) ||
                             b.getIsbn().equalsIgnoreCase(keyword))
                .collect(Collectors.toList());
    }

    // 🎯 Recommend top-rated books not reviewed by the user
    public List<Book> getRecommendedBooks(Long userId) {
        List<Review> userReviews = reviewRepo.findByUserId(userId);
        Set<Long> reviewedBookIds = userReviews.stream()
                                               .map(Review::getBookId)
                                               .collect(Collectors.toSet());

        // Calculate average rating for each book
        Map<Long, Double> averageRatings = reviewRepo.findAll().stream()
                .collect(Collectors.groupingBy(
                        Review::getBookId,
                        Collectors.averagingDouble(Review::getRating)
                ));

        return averageRatings.entrySet().stream()
                .filter(entry -> !reviewedBookIds.contains(entry.getKey()))
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(5)
                .map(entry -> bookRepo.findById(entry.getKey()).orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // 📈 Trending = most reviewed books
    public List<Book> getTrendingBooks() {
        Map<Long, Long> reviewCounts = reviewRepo.findAll().stream()
                .collect(Collectors.groupingBy(
                        Review::getBookId,
                        Collectors.counting()
                ));

        return reviewCounts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .map(entry -> bookRepo.findById(entry.getKey()).orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // 📝 Reviews for a specific book
    public List<Review> getReviewsForBook(Long bookId) {
        return reviewRepo.findByBookId(bookId);
    }

    // ➕ Add a new review
    public Review addReview(Review review) {
        return reviewRepo.save(review);
    }
}
