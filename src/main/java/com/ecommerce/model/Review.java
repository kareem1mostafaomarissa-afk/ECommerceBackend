package com.ecommerce.model;

public class Review {

    private int id;
    private int userId;
    private String username;
    private int productId;
    private int rating;
    private String comment;
    private String createdAt;

    public Review() {
    }

    public Review(int userId, int productId, int rating, String comment) {
        this.userId = userId;
        this.productId = productId;
        this.rating = rating;
        this.comment = comment;
    }

    public Review(int id, int userId, String username, int productId, int rating, String comment, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.productId = productId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Review [id=" + id + ", userId=" + userId + ", username=" + username +
                ", productId=" + productId + ", rating=" + rating + "]";
    }
}