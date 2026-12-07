package com.nexapos.app;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;

public class ReportsActivity extends NexaActivity {
    public static final String EXTRA_REPORT_TYPE = "selected_report_type";

    private Spinner reportType;
    private ListView reportList;
    private TextView totalLabel;
    private int requestCounter;   // ignores late answers of an older selection

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        reportType = findViewById(R.id.spReportType);
        reportList = findViewById(R.id.lvReport);
        totalLabel = findViewById(R.id.txtReportTotal);

        // Launch the exact report chosen from the hamburger navigation.
        int selectedReport = getIntent().getIntExtra(EXTRA_REPORT_TYPE, 0);
        if (selectedReport >= 0 && selectedReport < reportType.getCount()) {
            reportType.setSelection(selectedReport);
        }
        reportType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refreshReport(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        refreshReport(reportType.getSelectedItemPosition());
    }


    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        int selectedReport = intent.getIntExtra(EXTRA_REPORT_TYPE, 0);
        if (selectedReport >= 0 && selectedReport < reportType.getCount()) {
            reportType.setSelection(selectedReport);
            refreshReport(selectedReport);
        }
    }

    // Loads the chosen report from the API (sales.php, purchases.php or products.php).
    private void refreshReport(int which) {
        final int request = ++requestCounter;
        String file = which == 1 ? "purchases.php" : which == 2 ? "products.php" : "sales.php";
        ApiClient.get(this, file, response -> {
            if (request != requestCounter) {
                return;
            }
            showReport(which, response);
        });
    }

    private void showReport(int which, String response) {
        ArrayList<String> rows = new ArrayList<>();
        double total;
        if (which == 1) {
            ArrayList<PurchaseRecord> purchases = ApiClient.parsePurchases(response);
            for (PurchaseRecord purchase : purchases) {
                rows.add(purchase.toString());
            }
            total = Stats.totalPurchases(purchases);
        } else if (which == 2) {
            ArrayList<Product> products = ApiClient.parseProducts(response);
            for (Product item : products) {
                rows.add(getString(R.string.item_stock_format,
                        item.getName(), item.getCategory(), item.getQuantity(),
                        getString(R.string.money_format, item.getPurchasePrice())));
            }
            total = Stats.stockValue(products);
        } else {
            ArrayList<SaleRecord> sales = ApiClient.parseSales(response);
            for (SaleRecord sale : sales) {
                rows.add(sale.toString());
            }
            total = Stats.totalSales(sales);
        }
        if (rows.isEmpty()) {
            rows.add(getString(R.string.report_empty));
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.row_simple, R.id.txtRowSimple, rows);
        reportList.setAdapter(adapter);
        totalLabel.setText(getString(R.string.money_format, total));
    }
}
