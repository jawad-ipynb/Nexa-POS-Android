package com.nexapos.app;

import org.json.JSONObject;

import java.util.Locale;

public class PurchaseRecord {
    private final String productName;
    private final int quantity;
    private final double price;
    private final double total;
    private final String paymentStatus;
    private final String dateTime;

    public PurchaseRecord(String productName, int quantity, double price,
                          double total, String paymentStatus, String dateTime) {
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.total = total;
        this.paymentStatus = paymentStatus;
        this.dateTime = dateTime;
    }

    /** Builds a PurchaseRecord from one JSON object sent by purchases.php. */
    public static PurchaseRecord fromJson(JSONObject json) {
        return new PurchaseRecord(json.optString("product_name"), json.optInt("quantity"),
                json.optDouble("price"), json.optDouble("total"),
                json.optString("payment_status"), json.optString("date_time"));
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public double getTotal() {
        return total;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getDateTime() {
        return dateTime;
    }


    @Override
    public String toString() {
        return String.format(Locale.US, "%s × %d | Rs %.2f | %s | %s",
                productName, quantity, total, paymentStatus, dateTime);
    }
}
