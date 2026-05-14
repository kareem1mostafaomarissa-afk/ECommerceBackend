package com.ecommerce.service;

import com.ecommerce.dao.ProductDao;
import com.ecommerce.model.Product;
import com.ecommerce.util.RedisUtil;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for products:
 *  - caching product list in Redis
 *  - adding / deleting / listing products
 */
public class ProductService {

    private ProductDao productDao;
    private Gson gson;

    // Cache key for the full product list
    private static final String PRODUCTS_CACHE_KEY = "cache:products";
    // Cache TTL in seconds (5 minutes)
    private static final int CACHE_TTL = 300;

    public ProductService() {
        this.productDao = new ProductDao();
        this.gson = new Gson();
    }

    /**
     * Returns all products, trying Redis cache first.
     * If cache miss, fetches from DB and updates cache.
     */
    public List<Product> getAllProducts() {
        // Try cache
        String cachedJson = RedisUtil.getCachedData(PRODUCTS_CACHE_KEY);
        if (cachedJson != null && !cachedJson.isEmpty()) {
            Type listType = new TypeToken<List<Product>>(){}.getType();
            return gson.fromJson(cachedJson, listType);
        }

        // Cache miss – get from DB
        List<Product> products = productDao.findAll();
        if (products == null) {
            products = new ArrayList<>();
        }

        // Store in cache for next time
        String json = gson.toJson(products);
        RedisUtil.cacheData(PRODUCTS_CACHE_KEY, json, CACHE_TTL);

        return products;
    }

    /**
     * Fetches a single product by ID.
     */
    public Product getProductById(int id) {
        return productDao.findById(id);
    }

    /**
     * Adds a new product. Clears product cache afterward.
     * Only admins should call this (checked in servlet).
     */
    public boolean addProduct(Product product) {
        boolean result = productDao.save(product);
        if (result) {
            // Invalidate cache so new product appears immediately
            RedisUtil.deleteCache(PRODUCTS_CACHE_KEY);
        }
        return result;
    }

    /**
     * Deletes a product by ID. Clears cache.
     */
    public boolean deleteProduct(int productId) {
        boolean result = productDao.deleteById(productId);
        if (result) {
            RedisUtil.deleteCache(PRODUCTS_CACHE_KEY);
        }
        return result;
    }

    /**
     * Updates an existing product. Clears cache.
     */
    public boolean updateProduct(Product product) {
        boolean result = productDao.update(product);
        if (result) {
            RedisUtil.deleteCache(PRODUCTS_CACHE_KEY);
        }
        return result;
    }
}