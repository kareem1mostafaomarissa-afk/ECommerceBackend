package com.ecommerce.service;

import com.ecommerce.dao.ReviewDao;
import com.ecommerce.model.Review;

import java.util.List;

/**
 * Handles review-related operations.
 * Keeps logic simple – validation and forwarding to DAO.
 */
public class ReviewService {

    private ReviewDao reviewDao;

    public ReviewService() {
        this.reviewDao = new ReviewDao();
    }

    /**
     * Submits a review after basic checks.
     * Returns a message for the user.
     */
    public String submitReview(int userId, int productId, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            return "Rating must be between 1 and 5.";
        }
        if (comment == null || comment.trim().isEmpty()) {
            return "Please write a short comment.";
        }

        Review review = new Review(userId, productId, rating, comment.trim());
        boolean saved = reviewDao.save(review);
        if (saved) {
            return "Thank you for your review!";
        } else {
            return "Could not save your review. Please try again later.";
        }
    }

    /**
     * Gets all reviews for a specific product.
     */
    public List<Review> getReviewsByProduct(int productId) {
        return reviewDao.findByProductId(productId);
    }

    /**
     * Returns the average rating for a product.
     * Formatted to one decimal place.
     */
    public double getAverageRating(int productId) {
        return reviewDao.getAverageRating(productId);
    }
}