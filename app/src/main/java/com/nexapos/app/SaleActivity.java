package com.nexapos.app;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Responsive retail checkout (the "Sales Orders" tab). In landscape the catalog sits on
 * the left and the checkout panel on the right. Portrait mode stacks the catalog and
 * order detail for phone screens, with the total and Complete sale button pinned below.
 *
 * Phase 3: products come from products.php and every sale line is sent to sales.php.
 */
@SuppressWarnings("deprecation")
public class SaleActivity extends NexaActivity {
    private static final int REQUEST_CUSTOMER = 101;
    private final ArrayList<CartLine> cart = new ArrayList<>();
    private final ArrayList<Product> products = new ArrayList<>();   // loaded from the API
    private Spinner productsSpinner;
    private ArrayAdapter<String> productNamesAdapter;
    private EditText quantityInput, unitPriceInput;
    private SeekBar discountInput;
    private RadioGroup paymentInput;
    private TextView discountLabel, totalLabel, subtotalLabel, customerLabel, cartCountLabel, emptyLabel;
    private GridLayout catalogGrid;
    private LinearLayout cartItemsContainer;
    private String selectedCustomer;
    private String categoryFilter = "";
    private String searchQuery = "";
    private TextView productCountLabel, cartCountHeroLabel;
    private boolean fillingSpinner;

    private static class CartLine {
        Product product;
        int quantity;
        CartLine(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }
    }


    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_sale);

        catalogGrid = findViewById(R.id.gridCatalog);
        productCountLabel = findViewById(R.id.txtSaleAvailableCount);
        cartCountHeroLabel = findViewById(R.id.txtSaleCartCountHero);

        // Search is a real control, not just a decorative preview field.
        EditText searchInput = findViewById(R.id.etCatalogSearch);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase(java.util.Locale.ROOT);
                renderCatalog();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
        cartItemsContainer = findViewById(R.id.cartItemsContainer);
        emptyLabel = findViewById(R.id.txtCartEmpty);
        cartCountLabel = findViewById(R.id.txtCartCount);
        subtotalLabel = findViewById(R.id.txtSubtotal);
        totalLabel = findViewById(R.id.txtSaleTotal);
        productsSpinner = findViewById(R.id.spSaleProduct);
        quantityInput = findViewById(R.id.etSaleQty);
        unitPriceInput = findViewById(R.id.etSaleUnitPrice);
        discountInput = findViewById(R.id.sbDiscount);
        discountLabel = findViewById(R.id.txtDiscountValue);
        paymentInput = findViewById(R.id.rgPayment);
        customerLabel = findViewById(R.id.txtSelectedCustomer);
        selectedCustomer = state == null
                ? getString(R.string.customer_selected_default)
                : state.getString("selected_customer", getString(R.string.customer_selected_default));
        customerLabel.setText(selectedCustomer);

        productsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                showSelectedPrice();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                unitPriceInput.setText("");
            }
        });
        discountInput.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                discountLabel.setText(getString(R.string.discount_value, progress));
                updateTotals();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) { }
            @Override
            public void onStopTrackingTouch(SeekBar bar) { }
        });
        findViewById(R.id.btnAddSelected).setOnClickListener(v -> addSelectedProduct());
        findViewById(R.id.btnClearCart).setOnClickListener(v -> {
            cart.clear();
            renderCart();
        });
        findViewById(R.id.btnCompleteSale).setOnClickListener(v -> completeSale());
        findViewById(R.id.btnSelectCustomer).setOnClickListener(v -> {
            Intent intent = new Intent(this, CustomersActivity.class);
            intent.putExtra(CustomersActivity.EXTRA_SELECT_MODE, true);
            // Assignment 02 explicitly requests the startActivityForResult callback approach.
            startActivityForResult(intent, REQUEST_CUSTOMER);
        });

        setupCategoryFilter(R.id.btnFilterAll, "");
        setupCategoryFilter(R.id.btnFilterClothing, "Clothing");
        setupCategoryFilter(R.id.btnFilterElectronics, "Electronics");
        setupCategoryFilter(R.id.btnFilterGrocery, "Grocery");
        setupCategoryFilter(R.id.btnFilterOther, "Other");
        updateTotals();
    }


    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    // GET products.php -> Product objects, then refresh Spinner, catalog and cart
    private void loadProducts() {
        ApiClient.get(this, "products.php", response -> {
            products.clear();
            products.addAll(ApiClient.parseProducts(response));
            syncCartWithProducts();
            refreshProductNames();
            renderCatalog();
            renderCart();
        });
    }

    // After a reload the Product objects are new: point every cart line to the fresh one
    // and drop lines whose product was deleted or is out of stock now.
    private void syncCartWithProducts() {
        for (int i = cart.size() - 1; i >= 0; i--) {
            CartLine line = cart.get(i);
            Product fresh = Stats.findProduct(products, line.product.getName());
            if (fresh == null || fresh.getQuantity() <= 0) {
                cart.remove(i);
            } else {
                line.product = fresh;
                line.quantity = Math.min(line.quantity, fresh.getQuantity());
            }
        }
    }


    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("selected_customer", selectedCustomer);
    }

    // Category filters
    private void setupCategoryFilter(int id, String filter) {
        findViewById(id).setOnClickListener(v -> {
            categoryFilter = filter;
            styleFilters();
            renderCatalog();
        });
    }

    private void styleFilters() {
        int[] ids = {R.id.btnFilterAll, R.id.btnFilterClothing, R.id.btnFilterElectronics,
                R.id.btnFilterGrocery, R.id.btnFilterOther};
        String[] types = {"", "Clothing", "Electronics", "Grocery", "Other"};
        for (int i = 0; i < ids.length; i++) {
            Button button = findViewById(ids[i]);
            boolean selected = categoryFilter.equals(types[i]);
            button.setBackgroundResource(selected
                    ? R.drawable.bg_chip_selected : R.drawable.bg_chip);
            button.setTextColor(getColor(selected ? R.color.primary : R.color.ink));
        }
    }

    private void refreshProductNames() {
        String previous = productsSpinner.getSelectedItem() == null
                ? null : productsSpinner.getSelectedItem().toString();
        fillingSpinner = true;
        productNamesAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Stats.productNames(products));
        productNamesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        productsSpinner.setAdapter(productNamesAdapter);
        if (previous != null) {
            int position = productNamesAdapter.getPosition(previous);
            if (position >= 0) productsSpinner.setSelection(position);
        }
        fillingSpinner = false;
        showSelectedPrice();
    }

    private Product selectedProduct() {
        Object selected = productsSpinner.getSelectedItem();
        return selected == null ? null : Stats.findProduct(products, selected.toString());
    }

    private void showSelectedPrice() {
        if (fillingSpinner) {
            return;
        }
        Product product = selectedProduct();
        unitPriceInput.setText(product == null ? ""
                : getString(R.string.numeric_price, product.getSalePrice()));
    }

    private int imageFor(Product product) {
        String name = product.getName().toLowerCase(java.util.Locale.ROOT);
        if (name.contains("jacket")) {
            return R.drawable.demo_jacket;
        }
        if (name.contains("sock")) {
            return R.drawable.demo_socks;
        }
        if (name.contains("backpack") || name.contains("pack")) {
            return R.drawable.demo_backpack;
        }
        if (name.contains("pants") || name.contains("cargo")) {
            return R.drawable.demo_pants;
        }
        if (name.contains("walking") || name.contains("zoom")) {
            return R.drawable.demo_sneaker_blue;
        }
        if (name.contains("shoe") || name.contains("sneaker") || name.contains("runner")) {
            return R.drawable.demo_sneaker_olive;
        }
        return R.drawable.ic_products;
    }

    // Product catalog
    private void renderCatalog() {
        catalogGrid.removeAllViews();
        int availableProducts = 0;
        for (Product item : products) {
            if (item.getQuantity() > 0) {
                availableProducts++;
            }
        }
        productCountLabel.setText(String.valueOf(availableProducts));
        int width = getResources().getConfiguration().screenWidthDp;
        boolean landscape = getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
        int columns = landscape ? (width >= 1000 ? 3 : 2) : (width < 340 ? 1 : 2);
        catalogGrid.setColumnCount(columns);
        for (Product product : products) {
            if (!categoryFilter.isEmpty()
                    && !product.getCategory().equalsIgnoreCase(categoryFilter)) {
                continue;
            }
            if (!searchQuery.isEmpty()
                    && !product.getName().toLowerCase(java.util.Locale.ROOT).contains(searchQuery)
                    && !product.getCategory().toLowerCase(java.util.Locale.ROOT).contains(searchQuery)) {
                continue;
            }
            View card = LayoutInflater.from(this).inflate(R.layout.row_catalog_item,
                    catalogGrid, false);
            ((TextView) card.findViewById(R.id.txtCatalogName)).setText(product.getName());
            ((TextView) card.findViewById(R.id.txtCatalogCategory)).setText(product.getCategory());
            ((TextView) card.findViewById(R.id.txtCatalogPrice)).setText(money(product.getSalePrice()));
            ((TextView) card.findViewById(R.id.txtCatalogStock)).setText(
                    getString(R.string.stock_badge, product.getQuantity()));
            ((ImageView) card.findViewById(R.id.imgCatalog)).setImageResource(imageFor(product));
            Button add = card.findViewById(R.id.btnCardAdd);
            add.setEnabled(product.getQuantity() > 0);
            add.setOnClickListener(v -> {
                int position = productNamesAdapter.getPosition(product.getName());
                if (position >= 0) productsSpinner.setSelection(position);
                quantityInput.setText("1");
                addToCart(product, 1);
            });
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
            int gridGap = getResources().getDimensionPixelSize(R.dimen.spacing_tiny);
            params.setMargins(gridGap, gridGap, gridGap, gridGap);
            catalogGrid.addView(card, params);
        }
        styleFilters();
    }

    // Shopping cart
    private void addSelectedProduct() {
        Product product = selectedProduct();
        if (product == null) {
            toast(R.string.toast_no_product);
            return;
        }
        int quantity;
        try {
            quantity = Integer.parseInt(quantityInput.getText().toString().trim());
        } catch (NumberFormatException e) {
            toast(R.string.toast_enter_quantity);
            return;
        }
        if (quantity <= 0) {
            toast(R.string.toast_enter_quantity);
            return;
        }
        addToCart(product, quantity);
    }

    private void addToCart(Product product, int quantity) {
        CartLine line = findLine(product);
        int current = line == null ? 0 : line.quantity;
        if (quantity <= 0 || (long) current + quantity > product.getQuantity()) {
            Toast.makeText(this, getString(R.string.cart_stock_limit, product.getQuantity()),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (line == null) {
            cart.add(new CartLine(product, quantity));
        } else {
            line.quantity += quantity;
        }
        renderCart();
    }

    private CartLine findLine(Product product) {
        for (CartLine line : cart) {
            if (line.product.getName().equalsIgnoreCase(product.getName())) {
                return line;
            }
        }
        return null;
    }

    private void renderCart() {
        cartItemsContainer.removeAllViews();
        int count = 0;
        for (CartLine line : cart) {
            count += line.quantity;
            View item = LayoutInflater.from(this).inflate(R.layout.row_cart_item,
                    cartItemsContainer, false);
            ((TextView) item.findViewById(R.id.txtCartName)).setText(line.product.getName());
            ((TextView) item.findViewById(R.id.txtCartPrice)).setText(money(
                    line.product.getSalePrice() * line.quantity));
            ((TextView) item.findViewById(R.id.txtCartQty)).setText(String.valueOf(line.quantity));
            ((ImageView) item.findViewById(R.id.imgCart)).setImageResource(imageFor(line.product));
            item.findViewById(R.id.btnCartMinus).setOnClickListener(v -> {
                line.quantity--;
                if (line.quantity <= 0) cart.remove(line);
                renderCart();
            });
            item.findViewById(R.id.btnCartPlus).setOnClickListener(v -> addToCart(line.product, 1));
            cartItemsContainer.addView(item);
        }
        emptyLabel.setVisibility(cart.isEmpty() ? View.VISIBLE : View.GONE);
        cartCountLabel.setText(getString(R.string.cart_item_count, count));
        cartCountHeroLabel.setText(String.valueOf(count));
        updateTotals();
    }

    private double subtotal() {
        double total = 0;
        for (CartLine line : cart) {
            total += line.quantity * line.product.getSalePrice();
        }
        return total;
    }

    private void updateTotals() {
        double sub = subtotal();
        int discount = discountInput.getProgress();
        subtotalLabel.setText(money(sub));
        totalLabel.setText(money(sub * (100.0 - discount) / 100.0));
    }

    // Complete the sale: calculate the total, then send every cart line to sales.php
    private void completeSale() {
        // The assignment also allows directly choosing a product + quantity from Spinner.
        if (cart.isEmpty()) {
            addSelectedProduct();
            if (cart.isEmpty()) {
                return;
            }
        }
        for (CartLine line : cart) {
            if (line.quantity <= 0 || line.quantity > line.product.getQuantity()) {
                toast(R.string.checkout_out_of_stock);
                return;
            }
            double lineTotal = line.quantity * line.product.getSalePrice()
                    * (100 - discountInput.getProgress()) / 100.0;
            if (!Double.isFinite(lineTotal)) {
                toast(R.string.toast_invalid_values);
                return;
            }
        }
        String payment = getString(R.string.pay_cash);
        if (paymentInput.getCheckedRadioButtonId() == R.id.rbPayCard) {
            payment = getString(R.string.pay_card);
        } else if (paymentInput.getCheckedRadioButtonId() == R.id.rbPayCredit) {
            payment = getString(R.string.pay_credit);
        }
        int discount = discountInput.getProgress();
        double grandTotal = subtotal() * (100.0 - discount) / 100.0;   // quantity x price - discount %
        findViewById(R.id.btnCompleteSale).setEnabled(false);          // no double tap while sending
        sendNextLine(new ArrayList<>(cart), 0, payment, discount, grandTotal);
    }

    // The server takes one product per request, so the lines are sent one after another.
    private void sendNextLine(ArrayList<CartLine> lines, int index, String payment,
                              int discount, double grandTotal) {
        if (index >= lines.size()) {
            findViewById(R.id.btnCompleteSale).setEnabled(true);
            quantityInput.setText("");
            discountInput.setProgress(0);
            totalLabel.setText(money(grandTotal));   // show the total of the finished sale
            Toast.makeText(this, getString(R.string.sale_done_total, money(grandTotal)),
                    Toast.LENGTH_LONG).show();
            loadProducts();                          // stock is up to date again
            return;
        }
        CartLine line = lines.get(index);
        double price = line.product.getSalePrice();
        double total = line.quantity * price * (100 - discount) / 100.0;
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("product_name", line.product.getName());
        fields.put("customer_name", selectedCustomer);
        fields.put("quantity", String.valueOf(line.quantity));
        fields.put("price", String.valueOf(price));
        fields.put("discount", String.valueOf(discount));
        fields.put("total", String.valueOf(total));
        fields.put("payment_method", payment);
        ApiClient.post(this, "sales.php", fields, new ApiClient.Callback() {
            @Override
            public void onSuccess(String response) {
                ApiClient.Reply reply = ApiClient.parseReply(response);
                if (!reply.success) {
                    // e.g. "Not enough stock": keep the unsent lines in the cart
                    Toast.makeText(SaleActivity.this, reply.message, Toast.LENGTH_LONG).show();
                    findViewById(R.id.btnCompleteSale).setEnabled(true);
                    loadProducts();
                    return;
                }
                cart.remove(line);   // this line is saved on the server
                sendNextLine(lines, index + 1, payment, discount, grandTotal);
            }

            @Override
            public void onFailure() {
                findViewById(R.id.btnCompleteSale).setEnabled(true);
            }
        });
    }


    @Override
    // Receive a customer selected from CustomersActivity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CUSTOMER && resultCode == RESULT_OK && data != null) {
            String result = data.getStringExtra(CustomersActivity.EXTRA_SELECTED_CUSTOMER);
            if (result != null) {
                selectedCustomer = result;
                customerLabel.setText(result);
            }
        }
    }

    private String money(double value) {
        return getString(R.string.money_format, value);
    }

    private void toast(int msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
