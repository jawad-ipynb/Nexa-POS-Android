package com.nexapos.app;

import org.json.JSONObject;

public class Product {
    private final int id;
    private final String name;
    private final String category;
    private final double salePrice;
    private double purchasePrice;
    private int quantity;
    private final boolean taxable;

    public Product(int id, String name, String category, double salePrice,
                   double purchasePrice, int quantity, boolean taxable) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.salePrice = salePrice;
        this.purchasePrice = purchasePrice;
        this.quantity = quantity;
        this.taxable = taxable;
    }

    /** Builds a Product from one JSON object sent by products.php. */
    public static Product fromJson(JSONObject json) {
        return new Product(json.optInt("id"), json.optString("name"),
                json.optString("category"), json.optDouble("sale_price"),
                json.optDouble("purchase_price"), json.optInt("quantity"),
                json.optBoolean("taxable"));
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getSalePrice() {
        return salePrice;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isTaxable() {
        return taxable;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
    }
}
