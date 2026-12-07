package com.nexapos.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class CustomersActivity extends NexaActivity {
    public static final String EXTRA_SELECT_MODE = "select_mode";
    public static final String EXTRA_SELECTED_CUSTOMER = "selected_customer";

    private EditText nameInput, phoneInput, addressInput;
    private RadioGroup typeInput;
    private ArrayAdapter<Customer> adapter;
    private boolean selectMode;
    private final ArrayList<Customer> customers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customers);
        selectMode = getIntent().getBooleanExtra(EXTRA_SELECT_MODE, false);
        nameInput = findViewById(R.id.etCustomerName);
        phoneInput = findViewById(R.id.etCustomerPhone);
        addressInput = findViewById(R.id.etCustomerAddress);
        typeInput = findViewById(R.id.rgCustomerType);
        if (selectMode) {
            ((TextView) findViewById(R.id.txtListTip)).setText(R.string.tip_customer_list);
        }

        adapter = new ArrayAdapter<>(this, R.layout.row_simple, R.id.txtRowSimple, customers);
        ListView list = findViewById(R.id.lvCustomers);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Customer customer = adapter.getItem(position);
            if (customer == null) {
                return;
            }
            if (selectMode) {
                Intent result = new Intent();
                result.putExtra(EXTRA_SELECTED_CUSTOMER, customer.getName());
                setResult(RESULT_OK, result);
                finish();
            } else {
                Toast.makeText(this, getString(R.string.toast_customer_tapped,
                        customer.getName()), Toast.LENGTH_SHORT).show();
            }
        });
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            Customer customer = adapter.getItem(position);
            if (customer == null || customer.getPhone().isEmpty()) {
                Toast.makeText(this, R.string.toast_no_phone, Toast.LENGTH_SHORT).show();
                return true;
            }
            Intent dial = new Intent(Intent.ACTION_DIAL,
                    Uri.parse("tel:" + Uri.encode(customer.getPhone())));
            if (dial.resolveActivity(getPackageManager()) != null) {
                startActivity(dial);
            } else {
                Toast.makeText(this, R.string.toast_no_phone, Toast.LENGTH_SHORT).show();
            }
            return true;
        });
        findViewById(R.id.btnAddCustomer).setOnClickListener(v -> addCustomer());
        findViewById(R.id.btnClearCustomer).setOnClickListener(v -> clearFields());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomers();
    }

    // GET customers.php -> Customer objects -> adapter
    private void loadCustomers() {
        ApiClient.get(this, "customers.php", response -> {
            customers.clear();
            customers.addAll(ApiClient.parseCustomers(response));
            adapter.notifyDataSetChanged();
        });
    }

    private void addCustomer() {
        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, R.string.toast_required_customer, Toast.LENGTH_SHORT).show();
            return;
        }
        String type = getString(typeInput.getCheckedRadioButtonId() == R.id.rbWholesale
                ? R.string.customer_wholesale : R.string.customer_retail);
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("name", name);
        fields.put("phone", phone);
        fields.put("address", address);
        fields.put("type", type);
        ApiClient.post(this, "customers.php", fields, response -> {
            ApiClient.Reply reply = ApiClient.parseReply(response);
            Toast.makeText(this, reply.message, Toast.LENGTH_SHORT).show();
            if (reply.success) {
                clearFields();
                loadCustomers();
            }
        });
    }

    private void clearFields() {
        nameInput.setText("");
        phoneInput.setText("");
        addressInput.setText("");
        typeInput.check(R.id.rbRetail);
        nameInput.requestFocus();
    }
}
