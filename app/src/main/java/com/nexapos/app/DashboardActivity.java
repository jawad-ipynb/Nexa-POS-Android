package com.nexapos.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Mobile dashboard: Sales Activity, Inventory Summary, Product Details and quick actions.
 * Everything is calculated from the data loaded from the PHP API.
 */
public class DashboardActivity extends NexaActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Sales Activity cards
        findViewById(R.id.cardUnitsSold).setOnClickListener(v -> openReport(0));
        findViewById(R.id.cardSalesCount).setOnClickListener(v -> openReport(0));
        findViewById(R.id.cardUnpaid).setOnClickListener(v -> openReport(1));
        findViewById(R.id.cardSalesTotal).setOnClickListener(v -> openReport(0));

        // Inventory Summary cards
        findViewById(R.id.cardInHand).setOnClickListener(v -> open(ProductsActivity.class));
        findViewById(R.id.cardReceived).setOnClickListener(v -> openReport(1));

        // Quick actions (same shortcuts as the original dashboard)
        findViewById(R.id.btnSaleHero).setOnClickListener(v -> open(SaleActivity.class));
        findViewById(R.id.btnProducts).setOnClickListener(v -> open(ProductsActivity.class));
        findViewById(R.id.btnCustomers).setOnClickListener(v -> open(CustomersActivity.class));
        findViewById(R.id.btnSale).setOnClickListener(v -> open(SaleActivity.class));
        findViewById(R.id.btnPurchase).setOnClickListener(v -> open(PurchaseActivity.class));
        findViewById(R.id.btnReports).setOnClickListener(v -> open(ReportsActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSales();
        loadPurchases();
        loadProducts();
    }

    // Sales Activity (GET sales.php)
    private void loadSales() {
        ApiClient.get(this, "sales.php", response -> {
            ArrayList<SaleRecord> sales = ApiClient.parseSales(response);
            showCount(R.id.txtUnitsSold, Stats.unitsSold(sales));
            showCount(R.id.txtSalesCount, sales.size());
            showAmount(R.id.txtSalesTotal, Stats.totalSales(sales));
        });
    }

    // Unpaid + received + total purchases (GET purchases.php)
    private void loadPurchases() {
        ApiClient.get(this, "purchases.php", response -> {
            ArrayList<PurchaseRecord> purchases = ApiClient.parsePurchases(response);
            showCount(R.id.txtUnpaidCount, Stats.unpaidCount(purchases, getString(R.string.unpaid)));
            showCount(R.id.txtReceived, Stats.unitsPurchased(purchases));
            showAmount(R.id.txtPurchaseTotal, Stats.totalPurchases(purchases));
        });
    }

    // Inventory Summary + Product Details (GET products.php)
    private void loadProducts() {
        ApiClient.get(this, "products.php", response -> {
            ArrayList<Product> products = ApiClient.parseProducts(response);
            showCount(R.id.txtInHand, Stats.unitsInHand(products));
            showCount(R.id.txtActiveItems, products.size());
            showCount(R.id.txtLowStock, Stats.lowStock(products).size());
            showAmount(R.id.txtStockValue, Stats.stockValue(products));
        });
    }

    private void open(Class<? extends Activity> screen) {
        startActivity(new Intent(this, screen));
    }

    private void openReport(int reportIndex) {
        Intent intent = new Intent(this, ReportsActivity.class);
        intent.putExtra(ReportsActivity.EXTRA_REPORT_TYPE, reportIndex);
        startActivity(intent);
    }

    private void showAmount(int textViewId, double amount) {
        TextView view = findViewById(textViewId);
        view.setText(getString(R.string.money_format, amount));
    }

    private void showCount(int textViewId, int value) {
        TextView view = findViewById(textViewId);
        view.setText(getString(R.string.whole_number, value));
    }
}
