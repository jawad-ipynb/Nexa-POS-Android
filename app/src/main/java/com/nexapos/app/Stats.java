package com.nexapos.app;

import java.util.ArrayList;
import java.util.List;

/**
 * Calculations over lists that were loaded from the server (the in-memory
 * DataStore of Assignment 2 is gone; nothing is stored here).
 */
public final class Stats {
    /** Items with fewer units than this are flagged as low stock. */
    public static final int LOW_STOCK_LIMIT = 5;

    private Stats() { }

    public static ArrayList<String> productNames(List<Product> products) {
        ArrayList<String> names = new ArrayList<>();
        for (Product product : products) {
            names.add(product.getName());
        }
        return names;
    }

    public static Product findProduct(List<Product> products, String name) {
        if (name == null) {
            return null;
        }
        for (Product product : products) {
            if (product.getName().equalsIgnoreCase(name.trim())) {
                return product;
            }
        }
        return null;
    }

    public static double totalSales(List<SaleRecord> sales) {
        double total = 0;
        for (SaleRecord sale : sales) {
            total += sale.getTotal();
        }
        return total;
    }

    public static double totalPurchases(List<PurchaseRecord> purchases) {
        double total = 0;
        for (PurchaseRecord purchase : purchases) {
            total += purchase.getTotal();
        }
        return total;
    }

    public static double stockValue(List<Product> products) {
        double total = 0;
        for (Product product : products) {
            total += product.getQuantity() * product.getPurchasePrice();
        }
        return total;
    }

    public static int unitsInHand(List<Product> products) {
        int total = 0;
        for (Product product : products) {
            total += product.getQuantity();
        }
        return total;
    }

    public static int unitsSold(List<SaleRecord> sales) {
        int total = 0;
        for (SaleRecord sale : sales) {
            total += sale.getQuantity();
        }
        return total;
    }

    public static int unitsPurchased(List<PurchaseRecord> purchases) {
        int total = 0;
        for (PurchaseRecord purchase : purchases) {
            total += purchase.getQuantity();
        }
        return total;
    }

    public static int unpaidCount(List<PurchaseRecord> purchases, String unpaidLabel) {
        int count = 0;
        for (PurchaseRecord purchase : purchases) {
            if (unpaidLabel.equals(purchase.getPaymentStatus())) {
                count++;
            }
        }
        return count;
    }

    public static ArrayList<Product> lowStock(List<Product> products) {
        ArrayList<Product> low = new ArrayList<>();
        for (Product product : products) {
            if (product.getQuantity() < LOW_STOCK_LIMIT) {
                low.add(product);
            }
        }
        return low;
    }
}
