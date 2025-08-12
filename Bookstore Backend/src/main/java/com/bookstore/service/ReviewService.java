package com.bookstore.service;

import com.bookstore.model.Review;
import com.bookstore.repository.ReviewRepository;
import com.bookstore.model.User;
import com.bookstore.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepo;
    private final BookRepository bookRepo;
    private final UserService userService;

    public ReviewService(ReviewRepository reviewRepo, BookRepository bookRepo, UserService userService) {
        this.reviewRepo = reviewRepo;
        this.bookRepo = bookRepo;
        this.userService = userService;
    }

    public Review submitReview(Review review) {
        User user = userService.getCurrentUser();

        if (!bookRepo.existsById(review.getBookId())) {
            throw new RuntimeException("Invalid book ID");
        }

        review.setUserId(user.getId()); // Automatically set the user ID
        return reviewRepo.save(review);
    }

    public List<Review> getReviewsByBookId(Long bookId) {
        return reviewRepo.findByBookId(bookId);
    }

    public List<Review> getMyReviews() {
        User user = userService.getCurrentUser();
        return reviewRepo.findByUserId(user.getId());
    }

    public void deleteReview(Long reviewId) {
        reviewRepo.deleteById(reviewId);
    }
}
