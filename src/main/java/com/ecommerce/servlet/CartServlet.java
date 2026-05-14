package com.ecommerce.servlet;

import com.ecommerce.model.CartItem;
import com.ecommerce.service.CartService;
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

public class CartServlet extends HttpServlet {
    private CartService cartService = new CartService();
    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        Map<String, String> result = new HashMap<>();
        String path = req.getPathInfo();
        int userId = getUserId(req);

        if (userId == 0) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            result.put("error", "Login required.");
            resp.getWriter().write(gson.toJson(result));
            return;
        }

        if ("/add".equals(path)) {
            String productIdParam = req.getParameter("productId");
            if (productIdParam == null) {
                result.put("error", "productId is required.");
            } else {
                int productId = Integer.parseInt(productIdParam);
                boolean ok = cartService.addToCart(userId, productId);
                result.put("message", ok ? "Added to cart!" : "Failed to add.");
            }
        } else if ("/remove".equals(path)) {
            String cartIdParam = req.getParameter("cartId");
            if (cartIdParam == null) {
                result.put("error", "cartId is required.");
            } else {
                int cartId = Integer.parseInt(cartIdParam);
                boolean ok = cartService.removeFromCart(cartId);
                result.put("message", ok ? "Removed from cart." : "Failed to remove.");
            }
        } else if ("/checkout".equals(path)) {
            int count = cartService.checkout(userId);
            if (count > 0) {
                result.put("message", "Checkout successful! " + count + " items purchased.");
            } else {
                result.put("error", "Cart is empty.");
            }
        } else {
            result.put("error", "Unknown endpoint.");
        }
        resp.getWriter().write(gson.toJson(result));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        int userId = getUserId(req);
        if (userId == 0) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"error\": \"Login required.\"}");
            return;
        }
        List<CartItem> items = cartService.getCartItems(userId);
        resp.getWriter().write(gson.toJson(items));
    }

    private int getUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            com.ecommerce.model.User user = (com.ecommerce.model.User) session.getAttribute("user");
            return user.getId();
        }
        Object attr = req.getAttribute("userId");
        if (attr != null) return (int) attr;
        return 0;
    }
}