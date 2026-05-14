package com.ecommerce.servlet;

import com.ecommerce.model.Purchase;
import com.ecommerce.service.PurchaseService;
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

public class PurchaseServlet extends HttpServlet {
    private PurchaseService purchaseService = new PurchaseService();
    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        Map<String, String> result = new HashMap<>();
        String path = req.getPathInfo();

        if ("/add".equals(path)) {
            // الحصول على userId من الجلسة أو JWT
            int userId = getUserId(req);
            if (userId == 0) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                result.put("error", "You must be logged in to make a purchase.");
                resp.getWriter().write(gson.toJson(result));
                return;
            }
            String productIdParam = req.getParameter("productId");
            if (productIdParam == null) {
                result.put("error", "productId is required.");
                resp.getWriter().write(gson.toJson(result));
                return;
            }
            int productId = Integer.parseInt(productIdParam);
            boolean success = purchaseService.buyProduct(userId, productId);
            if (success) {
                result.put("message", "Purchase successful!");
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                result.put("error", "Purchase failed.");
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
        List<Purchase> purchases = purchaseService.getUserPurchases(userId);
        resp.getWriter().write(gson.toJson(purchases));
    }

    private int getUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            com.ecommerce.model.User user = (com.ecommerce.model.User) session.getAttribute("user");
            return user.getId();
        }
        Object userIdAttr = req.getAttribute("userId");
        if (userIdAttr != null) return (int) userIdAttr;
        return 0;
    }
}