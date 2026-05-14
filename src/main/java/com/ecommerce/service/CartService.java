package com.ecommerce.service;

import com.ecommerce.dao.CartDao;
import com.ecommerce.dao.PurchaseDao;
import com.ecommerce.model.CartItem;

import java.util.List;

public class CartService {
    private CartDao cartDao = new CartDao();
    private PurchaseDao purchaseDao = new PurchaseDao();

    public boolean addToCart(int userId, int productId) {
        return cartDao.addItem(userId, productId);
    }

    public List<CartItem> getCartItems(int userId) {
        return cartDao.findByUserId(userId);
    }

    public boolean removeFromCart(int cartItemId) {
        return cartDao.removeItem(cartItemId);
    }

    public int checkout(int userId) {
        List<CartItem> items = cartDao.findByUserId(userId);
        if (items.isEmpty()) return 0;

        int count = 0;
        for (CartItem item : items) {
            boolean bought = purchaseDao.addPurchase(userId, item.getProductId());
            if (bought) count++;
        }
        if (count > 0) {
            cartDao.clearCart(userId);
        }
        return count;
    }
}