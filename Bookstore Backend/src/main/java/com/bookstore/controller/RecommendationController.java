package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.model.Review;
import com.bookstore.service.RecommendationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
@CrossOrigin("*")
public class RecommendationController {

    private final RecommendationService service;

    public RecommendationController(RecommendationService service) {
        this.service = service;
    }

    @GetMapping("/search")
    public List<Book> search(@RequestParam String keyword) {
        return service.searchBooks(keyword);
    }

    @GetMapping("/user/{userId}")
    public List<Book> recommended(@PathVariable Long userId) {
        return service.getRecommendedBooks(userId);
    }

    @GetMapping("/trending")
    public List<Book> trending() {
        return service.getTrendingBooks();
    }

    @GetMapping("/reviews/{bookId}")
    public List<Review> getReviews(@PathVariable Long bookId) {
        return service.getReviewsForBook(bookId);
    }

    @PostMapping("/reviews")
    public Review addReview(@RequestBody Review review) {
        return service.addReview(review);
    }
}
