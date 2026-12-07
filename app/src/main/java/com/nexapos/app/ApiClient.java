package com.nexapos.app;

import android.app.Activity;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;

/**
 * Talks to the PHP API. Every call runs in a background Thread (a network call on
 * the main thread throws NetworkOnMainThreadException) and the result is handed back
 * to the Activity through a Callback on the UI thread with runOnUiThread().
 * The server address comes from strings.xml (api_base_url), not from Java code.
 */
public final class ApiClient {

    public interface Callback {
        /** Called on the UI thread with the raw response text of the server. */
        void onSuccess(String response);

        /** Called on the UI thread when the server cannot be reached. */
        default void onFailure() { }
    }

    private static final int TIMEOUT_MS = 5000;
    private static long lastErrorToast = 0;   // several calls fail together: show one Toast

    private ApiClient() { }

    /** GET products.php, customers.php, ... */
    public static void get(Activity activity, String file, Callback callback) {
        request(activity, file, null, callback);
    }

    /** POST the given fields (form encoded) to a PHP file. */
    public static void post(Activity activity, String file, Map<String, String> fields,
                            Callback callback) {
        request(activity, file, fields, callback);
    }

    private static void request(Activity activity, String file, Map<String, String> fields,
                                Callback callback) {
        final String address = activity.getString(R.string.api_base_url) + file;
        new Thread(() -> {
            String result;
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(address).openConnection();
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                if (fields == null) {
                    connection.setRequestMethod("GET");
                } else {
                    connection.setRequestMethod("POST");
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type",
                            "application/x-www-form-urlencoded; charset=UTF-8");
                    byte[] body = encode(fields).getBytes(StandardCharsets.UTF_8);
                    try (OutputStream out = connection.getOutputStream()) {
                        out.write(body);
                    }
                }
                InputStream stream = connection.getResponseCode() >= 400
                        ? connection.getErrorStream() : connection.getInputStream();
                result = readAll(stream);
            } catch (Exception e) {
                result = null;   // no connection, timeout, bad address ...
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
            final String response = result;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                if (response == null) {
                    long now = System.currentTimeMillis();
                    if (now - lastErrorToast > 3000) {
                        lastErrorToast = now;
                        Toast.makeText(activity, R.string.toast_cannot_connect,
                                Toast.LENGTH_SHORT).show();
                    }
                    callback.onFailure();
                } else {
                    callback.onSuccess(response);
                }
            });
        }).start();
    }

    private static String encode(Map<String, String> fields) throws Exception {
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, String> field : fields.entrySet()) {
            if (text.length() > 0) {
                text.append('&');
            }
            text.append(URLEncoder.encode(field.getKey(), "UTF-8")).append('=')
                    .append(URLEncoder.encode(field.getValue(), "UTF-8"));
        }
        return text.toString();
    }

    private static String readAll(InputStream stream) throws Exception {
        if (stream == null) {
            return null;
        }
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line).append('\n');
            }
        }
        return text.toString();
    }

    // ---- JSON -> objects ----

    public static ArrayList<Product> parseProducts(String json) {
        ArrayList<Product> list = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                list.add(Product.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
            // bad reply: keep whatever was read so far
        }
        return list;
    }

    public static ArrayList<Customer> parseCustomers(String json) {
        ArrayList<Customer> list = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                list.add(Customer.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public static ArrayList<SaleRecord> parseSales(String json) {
        ArrayList<SaleRecord> list = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                list.add(SaleRecord.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public static ArrayList<PurchaseRecord> parsePurchases(String json) {
        ArrayList<PurchaseRecord> list = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                list.add(PurchaseRecord.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    /** Result of a POST: {"success":true/false,"message":"..."}. */
    public static final class Reply {
        public final boolean success;
        public final String message;

        Reply(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    public static Reply parseReply(String json) {
        try {
            JSONObject object = new JSONObject(json);
            return new Reply(object.optBoolean("success"), object.optString("message"));
        } catch (JSONException e) {
            return new Reply(false, "Invalid reply from server");
        }
    }
}
