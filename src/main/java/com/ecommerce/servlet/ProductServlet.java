package com.ecommerce.servlet;

import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.service.ProductService;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Product listing, single product, add (admin), delete (admin).
 * Mapped in web.xml to /api/products/*
 */
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024, // 1 MB
        maxFileSize = 1024 * 1024 * 5,   // 5 MB
        maxRequestSize = 1024 * 1024 * 10 // 10 MB
)
public class ProductServlet extends HttpServlet {

    private ProductService productService;
    private Gson gson;

    @Override
    public void init() {
        productService = new ProductService();
        gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        String idParam = req.getParameter("id");

        if (idParam != null) {
            try {
                int id = Integer.parseInt(idParam);
                Product product = productService.getProductById(id);
                if (product != null) {
                    resp.getWriter().write(gson.toJson(product));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"error\": \"Product not found.\"}");
                }
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\": \"Invalid product ID.\"}");
            }
        } else {
            List<Product> products = productService.getAllProducts();
            resp.getWriter().write(gson.toJson(products));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        Map<String, String> result = new HashMap<>();
        String path = req.getPathInfo();

        if ("/add".equals(path)) {
            handleAddProduct(req, resp, result);
        } else if ("/delete".equals(path)) {
            handleDeleteProduct(req, resp, result);
        } else {
            result.put("error", "Unknown product endpoint.");
        }
        resp.getWriter().write(gson.toJson(result));
    }

    private void handleAddProduct(HttpServletRequest req, HttpServletResponse resp,
                                  Map<String, String> result) throws IOException, ServletException {
        if (!isAdmin(req)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            result.put("error", "Admin privileges required.");
            return;
        }

        // قراءة البيانات من multipart/form-data
        String name = req.getParameter("name");
        String description = req.getParameter("description");
        String priceStr = req.getParameter("price");

        if (name == null || name.trim().isEmpty()) {
            result.put("error", "Product name is required.");
            return;
        }
        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price < 0) {
                result.put("error", "Price cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            result.put("error", "Invalid price value.");
            return;
        }

        // معالجة الصورة إن وجدت
        String imageUrl = null;
        Part filePart = req.getPart("imageFile");
        if (filePart != null && filePart.getSize() > 0) {
            String fileName = extractFileName(filePart);
            // حفظ الصورة في مجلد images داخل التطبيق
            String uploadDir = getServletContext().getRealPath("/images");
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
            File file = new File(dir, uniqueFileName);
            Files.copy(filePart.getInputStream(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            // المسار النسبي للمتصفح
            imageUrl = "images/" + uniqueFileName;
        }

        // إذا لم يرفع صورة، نستخدم URL افتراضي (أو نتركه فارغاً)
        if (imageUrl == null) {
            imageUrl = "https://via.placeholder.com/300";
        }

        int adminId = getCurrentUserId(req);
        Product product = new Product(name.trim(), description, price, imageUrl, adminId);
        boolean saved = productService.addProduct(product);
        if (saved) {
            result.put("message", "Product added successfully.");
        } else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            result.put("error", "Could not add product.");
        }
    }

    private void handleDeleteProduct(HttpServletRequest req, HttpServletResponse resp,
                                     Map<String, String> result) throws IOException {
        if (!isAdmin(req)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            result.put("error", "Admin privileges required.");
            return;
        }

        String idParam = req.getParameter("id");
        if (idParam == null) {
            result.put("error", "Product ID is required.");
            return;
        }
        try {
            int productId = Integer.parseInt(idParam);
            boolean deleted = productService.deleteProduct(productId);
            if (deleted) {
                result.put("message", "Product deleted successfully.");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                result.put("error", "Product not found.");
            }
        } catch (NumberFormatException e) {
            result.put("error", "Invalid product ID.");
        }
    }

    /**
     * استخراج اسم الملف من Part
     */
    private String extractFileName(Part part) {
        String contentDisp = part.getHeader("content-disposition");
        for (String token : contentDisp.split(";")) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf("=") + 2, token.length() - 1);
            }
        }
        return "product_image.jpg";
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            User user = (User) session.getAttribute("user");
            if (user != null && "admin".equals(user.getRole())) return true;
        }
        Object roleAttr = req.getAttribute("role");
        return "admin".equals(roleAttr);
    }

    private int getCurrentUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            User user = (User) session.getAttribute("user");
            if (user != null) return user.getId();
        }
        Object userIdAttr = req.getAttribute("userId");
        if (userIdAttr != null) return (int) userIdAttr;
        return 1;
    }
}