package com.ecommerce.service;

import com.ecommerce.dao.UserDao;
import com.ecommerce.model.User;
import com.ecommerce.util.JwtUtil;
import com.ecommerce.util.PasswordUtil;
import com.ecommerce.util.RedisUtil;

/**
 * Contains business logic related to users:
 * registration, login, account deletion, session token storage.
 */
public class UserService {

    private UserDao userDao;

    public UserService() {
        this.userDao = new UserDao();
    }

    /**
     * Registers a new user.
     * Returns a success message or error description.
     */
    public String register(String username, String email, String password) {
        // Basic validations
        if (username == null || username.trim().length() < 3) {
            return "Username must be at least 3 characters.";
        }
        if (email == null || !email.contains("@")) {
            return "Please enter a valid email.";
        }
        if (password == null || password.length() < 6) {
            return "Password must be at least 6 characters.";
        }

        // Check for duplicates
        if (userDao.existsByUsername(username)) {
            return "Username is already taken. Please choose another.";
        }
        if (userDao.existsByEmail(email)) {
            return "Email is already registered. Try logging in.";
        }

        // Hash the password before saving
        String hashedPassword = PasswordUtil.hashPassword(password);

        // Create the user with default role "user"
        User newUser = new User(username.trim(), email.trim(), hashedPassword, "user");

        boolean saved = userDao.save(newUser);
        if (saved) {
            return "Registration successful! You can now log in.";
        } else {
            return "Something went wrong during registration. Please try again.";
        }
    }

    /**
     * Authenticates a user with username and password.
     * Returns a JWT token if successful, or null.
     */
    public String login(String username, String password) {
        User user = userDao.findByUsername(username);
        if (user == null) {
            return null; // no user found
        }

        // Check password against stored hash
        if (PasswordUtil.checkPassword(password, user.getPasswordHash())) {
            // Generate a JWT token valid for 1 hour
            return JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        }
        return null;
    }

    /**
     * Stores the JWT token in Redis for session-like tracking.
     * We map "session:<username>" -> token, with same expiry as token.
     */
    public void storeSessionToken(String username, String token) {
        // 3600 seconds = 1 hour
        RedisUtil.cacheData("session:" + username, token, 3600);
    }

    /**
     * Gets the stored token from Redis (if still valid).
     */
    public String getSessionToken(String username) {
        return RedisUtil.getCachedData("session:" + username);
    }

    /**
     * Removes session token from Redis on logout.
     */
    public void removeSessionToken(String username) {
        RedisUtil.deleteCache("session:" + username);
    }

    /**
     * Deletes a user account given the user ID.
     */
    public boolean deleteAccount(int userId) {
        return userDao.deleteById(userId);
    }

    /**
     * Returns a User object by ID, or null if not found.
     */
    public User getUserById(int userId) {
        return userDao.findById(userId);
    }

    /**
     * Returns a User by username.
     */
    public User getUserByUsername(String username) {
        return userDao.findByUsername(username);
    }
}