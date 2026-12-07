package com.nexapos.app;

import org.json.JSONObject;

import java.util.Locale;

public class SaleRecord {
    private final String productName;
    private final String customerName;
    private final int quantity;
    private final double price;
    private final int discount;
    private final double total;
    private final String paymentMethod;
    private final String dateTime;

    public SaleRecord(String productName, String customerName, int quantity,
                      double price, int discount, double total,
                      String paymentMethod, String dateTime) {
        this.productName = productName;
        this.customerName = customerName;
        this.quantity = quantity;
        this.price = price;
        this.discount = discount;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.dateTime = dateTime;
    }

    /** Builds a SaleRecord from one JSON object sent by sales.php. */
    public static SaleRecord fromJson(JSONObject json) {
        return new SaleRecord(json.optString("product_name"), json.optString("customer_name"),
                json.optInt("quantity"), json.optDouble("price"), json.optInt("discount"),
                json.optDouble("total"), json.optString("payment_method"),
                json.optString("date_time"));
    }

    public String getProductName() {
        return productName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public int getDiscount() {
        return discount;
    }

    public double getTotal() {
        return total;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getDateTime() {
        return dateTime;
    }


    @Override
    public String toString() {
        return String.format(Locale.US, "%s × %d | Rs %.2f | %d%% off | %s | %s | %s",
                productName, quantity, total, discount, customerName, paymentMethod, dateTime);
    }
}
