package com.nexapos.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/**
 * "More" tab: everything that does not have its own bottom tab
 * (Customers, the three reports and shortcuts).
 */
public class MoreActivity extends NexaActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_more);

        findViewById(R.id.moreCustomers).setOnClickListener(v -> open(CustomersActivity.class));
        findViewById(R.id.moreSalesReport).setOnClickListener(v -> openReport(0));
        findViewById(R.id.morePurchaseReport).setOnClickListener(v -> openReport(1));
        findViewById(R.id.moreStockReport).setOnClickListener(v -> openReport(2));
        findViewById(R.id.moreNewSale).setOnClickListener(v -> open(SaleActivity.class));
        findViewById(R.id.moreNewPurchase).setOnClickListener(v -> open(PurchaseActivity.class));
    }

    private void open(Class<? extends Activity> screen) {
        startActivity(new Intent(this, screen));
    }

    private void openReport(int reportIndex) {
        Intent intent = new Intent(this, ReportsActivity.class);
        intent.putExtra(ReportsActivity.EXTRA_REPORT_TYPE, reportIndex);
        startActivity(intent);
    }
}
