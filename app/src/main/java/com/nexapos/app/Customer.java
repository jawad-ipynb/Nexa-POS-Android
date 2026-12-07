package com.nexapos.app;

import org.json.JSONObject;

public class Customer {
    private final String name;
    private final String phone;
    private final String address;
    private final String type;

    public Customer(String name, String phone, String address, String type) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.type = type;
    }

    /** Builds a Customer from one JSON object sent by customers.php. */
    public static Customer fromJson(JSONObject json) {
        return new Customer(json.optString("name"), json.optString("phone"),
                json.optString("address"), json.optString("type"));
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getType() {
        return type;
    }


    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}
