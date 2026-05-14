package com.ecommerce.servlet;

import com.ecommerce.model.Review;
import com.ecommerce.service.ReviewService;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles review submission and retrieval.
 * Mapped in web.xml to /api/reviews/*
 */
public class ReviewServlet extends HttpServlet {

    private ReviewService reviewService;
    private Gson gson;

    @Override
    public void init() {
        reviewService = new ReviewService();
        gson = new Gson();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        Map<String, String> result = new HashMap<>();
        if ("/submit".equals(req.getPathInfo())) {
            handleSubmitReview(req, resp, result);
        } else {
            result.put("error", "Unknown review endpoint.");
        }
        resp.getWriter().write(gson.toJson(result));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        String productIdParam = req.getParameter("productId");
        if (productIdParam == null) {
            resp.getWriter().write("{\"error\": \"productId parameter is required.\"}");
            return;
        }
        try {
            int productId = Integer.parseInt(productIdParam);
            List<Review> reviews = reviewService.getReviewsByProduct(productId);
            resp.getWriter().write(gson.toJson(reviews));
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Invalid productId.\"}");
        }
    }

    private void handleSubmitReview(HttpServletRequest req, HttpServletResponse resp,
                                    Map<String, String> result) throws IOException {
        int userId = 0;
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            userId = ((com.ecommerce.model.User) session.getAttribute("user")).getId();
        }
        if (userId == 0 && req.getAttribute("userId") != null) {
            userId = (int) req.getAttribute("userId");
        }
        if (userId == 0) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            result.put("error", "You must be logged in to submit a review.");
            return;
        }

        String productIdStr = req.getParameter("productId");
        String ratingStr = req.getParameter("rating");
        String comment = req.getParameter("comment");

        if (productIdStr == null || ratingStr == null) {
            result.put("error", "productId and rating are required.");
            return;
        }

        int productId, rating;
        try {
            productId = Integer.parseInt(productIdStr);
            rating = Integer.parseInt(ratingStr);
        } catch (NumberFormatException e) {
            result.put("error", "Invalid numeric values.");
            return;
        }

        String message = reviewService.submitReview(userId, productId, rating, comment);
        result.put("message", message);
        if (message.equals("Thank you for your review!")) {
            resp.setStatus(HttpServletResponse.SC_CREATED);
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}