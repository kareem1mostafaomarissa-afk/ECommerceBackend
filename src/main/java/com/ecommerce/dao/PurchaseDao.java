package com.ecommerce.dao;

import com.ecommerce.model.Purchase;
import com.ecommerce.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PurchaseDao {

    public boolean addPurchase(int userId, int productId) {
        String sql = "INSERT INTO purchases (user_id, product_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, productId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding purchase: " + e.getMessage());
            return false;
        }
    }

    public List<Purchase> findByUserId(int userId) {
        List<Purchase> list = new ArrayList<>();
        String sql = "SELECT p.id, p.user_id, p.product_id, p.purchase_date, pr.name, pr.price " +
                "FROM purchases p JOIN products pr ON p.product_id = pr.id " +
                "WHERE p.user_id = ? ORDER BY p.purchase_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Purchase purchase = new Purchase();
                    purchase.setId(rs.getInt("id"));
                    purchase.setUserId(rs.getInt("user_id"));
                    purchase.setProductId(rs.getInt("product_id"));
                    purchase.setPurchaseDate(rs.getString("purchase_date"));
                    purchase.setProductName(rs.getString("name"));
                    purchase.setProductPrice(rs.getDouble("price"));
                    list.add(purchase);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding purchases: " + e.getMessage());
        }
        return list;
    }
}