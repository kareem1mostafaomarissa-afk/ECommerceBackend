package com.ecommerce.servlet;

import com.ecommerce.model.User;
import com.ecommerce.service.UserService;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * User actions: register, login, logout, delete account.
 * Mapped in web.xml to /api/users/*
 */
public class UserServlet extends HttpServlet {

    private UserService userService;
    private Gson gson;

    @Override
    public void init() {
        userService = new UserService();
        gson = new Gson();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();
        resp.setContentType("application/json");
        Map<String, String> result = new HashMap<>();

        if ("/register".equals(path)) {
            handleRegister(req, result);
        } else if ("/login".equals(path)) {
            handleLogin(req, resp, result);
        } else if ("/logout".equals(path)) {
            handleLogout(req, resp, result);
        } else {
            result.put("error", "Unknown user endpoint.");
        }
        resp.getWriter().write(gson.toJson(result));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        Map<String, String> result = new HashMap<>();
        if ("/delete".equals(req.getPathInfo())) {
            handleDeleteAccount(req, resp, result);
        } else {
            result.put("error", "Unknown endpoint.");
        }
        resp.getWriter().write(gson.toJson(result));
    }

    // ---------- private helpers ----------

    private void handleRegister(HttpServletRequest req, Map<String, String> result) {
        String username = req.getParameter("username");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String message = userService.register(username, email, password);
        result.put("message", message);
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp,
                             Map<String, String> result) throws IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        String token = userService.login(username, password);
        if (token != null) {
            // Store in Redis (stateless part)
            userService.storeSessionToken(username, token);

            // Create session (stateful part)
            User user = userService.getUserByUsername(username);
            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);

            result.put("message", "Login successful.");
            result.put("token", token);
            result.put("role", user.getRole());
        } else {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            result.put("error", "Invalid username or password.");
        }
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp,
                              Map<String, String> result) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            User user = (User) session.getAttribute("user");
            if (user != null) {
                userService.removeSessionToken(user.getUsername());
            }
            session.invalidate();
        }
        result.put("message", "Logged out successfully.");
    }

    private void handleDeleteAccount(HttpServletRequest req, HttpServletResponse resp,
                                     Map<String, String> result) throws IOException {
        // Try to get user from session first
        HttpSession session = req.getSession(false);
        if (session != null) {
            User user = (User) session.getAttribute("user");
            if (user != null) {
                boolean ok = userService.deleteAccount(user.getId());
                if (ok) {
                    userService.removeSessionToken(user.getUsername());
                    session.invalidate();
                    result.put("message", "Account deleted.");
                } else {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    result.put("error", "Could not delete account.");
                }
                return;
            }
        }
        // Fallback to JWT attribute (set by AuthFilter)
        Object userIdAttr = req.getAttribute("userId");
        if (userIdAttr != null) {
            int userId = (int) userIdAttr;
            User user = userService.getUserById(userId);
            if (user != null) {
                boolean ok = userService.deleteAccount(userId);
                if (ok) {
                    userService.removeSessionToken(user.getUsername());
                    result.put("message", "Account deleted.");
                } else {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    result.put("error", "Could not delete account.");
                }
                return;
            }
        }
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        result.put("error", "You must be logged in to delete your account.");
    }
}