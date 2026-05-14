package com.ecommerce.service;

import com.ecommerce.dao.PurchaseDao;
import com.ecommerce.model.Purchase;

import java.util.List;

public class PurchaseService {
    private PurchaseDao purchaseDao = new PurchaseDao();

    public boolean buyProduct(int userId, int productId) {
        return purchaseDao.addPurchase(userId, productId);
    }

    public List<Purchase> getUserPurchases(int userId) {
        return purchaseDao.findByUserId(userId);
    }
}