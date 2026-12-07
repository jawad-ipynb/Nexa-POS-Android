package com.nexapos.app;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class PurchaseActivity extends NexaActivity {
    private final ArrayList<Product> products = new ArrayList<>();   // loaded from the API
    private Spinner productsSpinner;
    private EditText quantityInput, priceInput;
    private ToggleButton paidInput;
    private TextView totalLabel;
    private TextView currentStockLabel;
    private TextView projectedStockLabel;
    private TextView subtotalLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase);

        currentStockLabel = findViewById(R.id.txtPurchaseCurrentStock);
        projectedStockLabel = findViewById(R.id.txtPurchaseProjectedStock);
        subtotalLabel = findViewById(R.id.txtPurchaseSubtotal);
        productsSpinner = findViewById(R.id.spPurchaseProduct);
        quantityInput = findViewById(R.id.etPurchaseQty);
        priceInput = findViewById(R.id.etPurchaseUnitPrice);
        paidInput = findViewById(R.id.tbPaid);
        totalLabel = findViewById(R.id.txtPurchaseTotal);
        totalLabel.setText(getString(R.string.money_format, 0.0));

        productsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Product product = currentProduct();
                priceInput.setText(product == null ? ""
                        : getString(R.string.numeric_price, product.getPurchasePrice()));
                updatePreview();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                priceInput.setText("");
                updatePreview();
            }
        });
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { updatePreview(); }
            @Override
            public void afterTextChanged(Editable s) { }
        };
        quantityInput.addTextChangedListener(watcher);
        priceInput.addTextChangedListener(watcher);
        findViewById(R.id.btnCompletePurchase).setOnClickListener(v -> completePurchase());
    }


    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    // GET products.php -> Product objects -> Spinner
    private void loadProducts() {
        ApiClient.get(this, "products.php", response -> {
            products.clear();
            products.addAll(ApiClient.parseProducts(response));
            fillSpinner();
        });
    }

    private void fillSpinner() {
        String previous = productsSpinner.getSelectedItem() == null
                ? null : productsSpinner.getSelectedItem().toString();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Stats.productNames(products));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        productsSpinner.setAdapter(adapter);
        if (previous != null) {
            int index = adapter.getPosition(previous);
            if (index >= 0) productsSpinner.setSelection(index);
        }
        if (currentProduct() == null) priceInput.setText("");
        updatePreview();
    }

    private Product currentProduct() {
        Object name = productsSpinner.getSelectedItem();
        return name == null ? null : Stats.findProduct(products, name.toString());
    }

    private void updatePreview() {
        Product product = currentProduct();
        int currentStock = product == null ? 0 : product.getQuantity();
        int incomingQuantity = 0;
        double total = 0;

        try {
            incomingQuantity = Math.max(0,
                    Integer.parseInt(quantityInput.getText().toString().trim()));
            double price = Double.parseDouble(priceInput.getText().toString().trim());
            if (price > 0 && Double.isFinite(price)) {
                total = incomingQuantity * price;
            }
        } catch (NumberFormatException ignored) {
            // An empty field is normal while entering a purchase.
        }

        if (!Double.isFinite(total)) {
            total = 0;
        }
        currentStockLabel.setText(getString(R.string.purchase_stock_quantity, currentStock));
        long projected = (long) currentStock + incomingQuantity;
        projectedStockLabel.setText(getString(R.string.purchase_stock_quantity,
                (int) Math.min(projected, Integer.MAX_VALUE)));
        subtotalLabel.setText(getString(R.string.money_format, total));
        totalLabel.setText(getString(R.string.money_format, total));
    }

    private void completePurchase() {
        Product product = currentProduct();
        if (product == null) {
            Toast.makeText(this, R.string.toast_no_product, Toast.LENGTH_SHORT).show();
            return;
        }
        int quantity;
        double price;
        try {
            quantity = Integer.parseInt(quantityInput.getText().toString().trim());
        } catch (NumberFormatException ex) {
            Toast.makeText(this, R.string.toast_enter_quantity, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            price = Double.parseDouble(priceInput.getText().toString().trim());
        } catch (NumberFormatException ex) {
            Toast.makeText(this, R.string.toast_invalid_purchase_price, Toast.LENGTH_SHORT).show();
            return;
        }
        if (quantity <= 0) {
            Toast.makeText(this, R.string.toast_enter_quantity, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Double.isFinite(price) || price <= 0) {
            Toast.makeText(this, R.string.toast_invalid_purchase_price, Toast.LENGTH_SHORT).show();
            return;
        }
        if (Integer.MAX_VALUE - product.getQuantity() < quantity) {
            Toast.makeText(this, R.string.toast_invalid_values, Toast.LENGTH_SHORT).show();
            return;
        }
        double total = quantity * price;
        if (!Double.isFinite(total)) {
            Toast.makeText(this, R.string.toast_invalid_values, Toast.LENGTH_SHORT).show();
            return;
        }
        String status = getString(paidInput.isChecked() ? R.string.paid : R.string.unpaid);
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("product_name", product.getName());
        fields.put("quantity", String.valueOf(quantity));
        fields.put("price", String.valueOf(price));
        fields.put("total", String.valueOf(total));
        fields.put("payment_status", status);
        ApiClient.post(this, "purchases.php", fields, response -> {
            ApiClient.Reply reply = ApiClient.parseReply(response);
            Toast.makeText(this, reply.message, Toast.LENGTH_SHORT).show();
            if (reply.success) {
                quantityInput.setText("");
                loadProducts();   // stock and purchase price changed on the server
            }
        });
    }
}
