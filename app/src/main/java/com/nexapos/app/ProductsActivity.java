package com.nexapos.app;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProductsActivity extends NexaActivity {
    private EditText nameInput, salePriceInput, purchasePriceInput, quantityInput;
    private Spinner categoryInput;
    private CheckBox taxableInput;
    private ProductAdapter adapter;
    private final ArrayList<Product> products = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);
        nameInput = findViewById(R.id.etProductName);
        salePriceInput = findViewById(R.id.etSalePrice);
        purchasePriceInput = findViewById(R.id.etPurchasePrice);
        quantityInput = findViewById(R.id.etProductQty);
        categoryInput = findViewById(R.id.spCategory);
        taxableInput = findViewById(R.id.cbTaxable);

        adapter = new ProductAdapter(this, products);
        ListView list = findViewById(R.id.lvProducts);
        list.setAdapter(adapter);
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            Product product = adapter.getItem(position);
            if (product != null) {
                deleteProduct(product);
            }
            return true;
        });
        findViewById(R.id.btnAddProduct).setOnClickListener(v -> addProduct());
        findViewById(R.id.btnClearProduct).setOnClickListener(v -> clearFields());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    // GET products.php -> Product objects -> adapter
    private void loadProducts() {
        ApiClient.get(this, "products.php", response -> {
            products.clear();
            products.addAll(ApiClient.parseProducts(response));
            adapter.notifyDataSetChanged();
        });
    }

    // POST products.php (action = delete)
    private void deleteProduct(Product product) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("action", "delete");
        fields.put("id", String.valueOf(product.getId()));
        ApiClient.post(this, "products.php", fields, response -> {
            ApiClient.Reply reply = ApiClient.parseReply(response);
            Toast.makeText(this, reply.message, Toast.LENGTH_SHORT).show();
            loadProducts();
        });
    }

    private void addProduct() {
        String name = nameInput.getText().toString().trim();
        String saleText = salePriceInput.getText().toString().trim();
        String purchaseText = purchasePriceInput.getText().toString().trim();
        String quantityText = quantityInput.getText().toString().trim();
        if (name.isEmpty() || saleText.isEmpty() || purchaseText.isEmpty() || quantityText.isEmpty()) {
            toast(R.string.toast_required_product);
            return;
        }
        try {
            double sale = Double.parseDouble(saleText);
            double purchase = Double.parseDouble(purchaseText);
            int qty = Integer.parseInt(quantityText);
            if (!Double.isFinite(sale) || !Double.isFinite(purchase) || sale <= 0 || purchase <= 0 || qty < 0) {
                toast(R.string.toast_invalid_values);
                return;
            }
            Map<String, String> fields = new LinkedHashMap<>();
            fields.put("action", "add");
            fields.put("name", name);
            fields.put("category", categoryInput.getSelectedItem().toString());
            fields.put("sale_price", String.valueOf(sale));
            fields.put("purchase_price", String.valueOf(purchase));
            fields.put("quantity", String.valueOf(qty));
            fields.put("taxable", String.valueOf(taxableInput.isChecked()));
            ApiClient.post(this, "products.php", fields, response -> {
                ApiClient.Reply reply = ApiClient.parseReply(response);
                Toast.makeText(this, reply.message, Toast.LENGTH_SHORT).show();
                if (reply.success) {
                    clearFields();
                    loadProducts();
                }
            });
        } catch (NumberFormatException ex) {
            toast(R.string.toast_invalid_values);
        }
    }

    private void clearFields() {
        nameInput.setText("");
        salePriceInput.setText("");
        purchasePriceInput.setText("");
        quantityInput.setText("");
        categoryInput.setSelection(0);
        taxableInput.setChecked(false);
        nameInput.requestFocus();
    }

    private void toast(int resource) {
        Toast.makeText(this, resource, Toast.LENGTH_SHORT).show();
    }
}
