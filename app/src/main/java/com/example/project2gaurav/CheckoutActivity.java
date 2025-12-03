package com.example.project2gaurav;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.project2gaurav.cart.CartManager;
import com.example.project2gaurav.models.CartItem;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.stripe.android.PaymentConfiguration;
import com.stripe.android.paymentsheet.PaymentSheet;
import com.stripe.android.paymentsheet.PaymentSheetResult;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CheckoutActivity extends AppCompatActivity {

    private static final String BACKEND_BASE_URL =
            "https://ajio-stripe-server.vercel.app/";

    private static final MediaType JSON =
            MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient = new OkHttpClient();

    private PaymentSheet paymentSheet;
    private String paymentIntentClientSecret;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private ImageButton menuIcon, logoutIcon;
    private TextView headerTitle;

    private EditText firstNameEditText, lastNameEditText, addressEditText,
            aptEditText, cityEditText, provinceEditText,
            postalCodeEditText, emailEditText, phoneEditText, instructionsEditText;

    private TextView summarySubtotalText, summaryTaxText, summaryTotalText;

    private TextView paymentInfoText;
    private Button payButton;

    private DatabaseReference ordersRef;

    // 🔹 Values coming from Cart (final subtotal/tax/total after promo & donate)
    private double checkoutSubtotal = 0.0;
    private double checkoutTax = 0.0;
    private double checkoutTotal = 0.0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        getWindow().setStatusBarColor(Color.parseColor("#FF3264"));

        ordersRef = FirebaseDatabase.getInstance().getReference("orders");
        paymentSheet = new PaymentSheet(this, this::onPaymentSheetResult);

        initViews();
        setupHeaderAndDrawer();
        loadSummaryFromIntent();   // 🔹 get values from Cart
        bindSummary();

        payButton.setOnClickListener(v -> {
            if (!validateInputs()) return;
            startPaymentFlow();   // calls backend with email + amount
        });
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.checkoutDrawerLayout);
        navigationView = findViewById(R.id.navigationViewCheckout);

        menuIcon = findViewById(R.id.menuIcon);
        logoutIcon = findViewById(R.id.logoutIcon);
        headerTitle = findViewById(R.id.headerTitle);

        firstNameEditText = findViewById(R.id.firstNameEditText);
        lastNameEditText = findViewById(R.id.lastNameEditText);
        addressEditText = findViewById(R.id.addressEditText);
        aptEditText = findViewById(R.id.aptEditText);
        cityEditText = findViewById(R.id.cityEditText);
        provinceEditText = findViewById(R.id.provinceEditText);
        postalCodeEditText = findViewById(R.id.postalCodeEditText);
        emailEditText = findViewById(R.id.emailCheckoutEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        instructionsEditText = findViewById(R.id.instructionsEditText);

        summarySubtotalText = findViewById(R.id.summarySubtotal);
        summaryTaxText = findViewById(R.id.summaryTax);
        summaryTotalText = findViewById(R.id.summaryTotal);

        paymentInfoText = findViewById(R.id.paymentInfoText);
        payButton = findViewById(R.id.payButton);
        payButton.setEnabled(true);
    }

    private void setupHeaderAndDrawer() {
        headerTitle.setText("Checkout");

        menuIcon.setOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START));

        logoutIcon.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(CheckoutActivity.this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        navigationView.setCheckedItem(R.id.nav_checkout);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_products) {
                startActivity(new Intent(CheckoutActivity.this, ProductActivity.class));
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(CheckoutActivity.this, CartActivity.class));
            } else if (id == R.id.nav_checkout) {
                // already here
            } else if (id == R.id.nav_logout) {
                FirebaseAuth.getInstance().signOut();
                Intent i = new Intent(CheckoutActivity.this, LoginActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    // 🔹 Pull the amounts that CartActivity sent us
    private void loadSummaryFromIntent() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("total")) {
            checkoutSubtotal = intent.getDoubleExtra("subtotal",
                    CartManager.getInstance().getSubtotal());
            checkoutTax = intent.getDoubleExtra("tax",
                    CartManager.getInstance().getTax());
            checkoutTotal = intent.getDoubleExtra("total",
                    CartManager.getInstance().getTotal());
        } else {
            // Fallback if user somehow comes directly here
            checkoutSubtotal = CartManager.getInstance().getSubtotal();
            checkoutTax = CartManager.getInstance().getTax();
            checkoutTotal = CartManager.getInstance().getTotal();
        }
    }

    private void bindSummary() {
        summarySubtotalText.setText(String.format("Subtotal: $%.2f", checkoutSubtotal));
        summaryTaxText.setText(String.format("Tax: $%.2f", checkoutTax));
        summaryTotalText.setText(String.format("Total: $%.2f", checkoutTotal));

        payButton.setText(String.format("Pay $%.2f with card", checkoutTotal));
    }

    private void startPaymentFlow() {
        double total = checkoutTotal;   // 🔹 use adjusted total (after promo/donate)
        if (total <= 0) {
            Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        long amountInCents = Math.round(total * 100);
        String email = emailEditText.getText().toString().trim();

        JSONObject payload = new JSONObject();
        try {
            payload.put("amount", amountInCents);
            payload.put("currency", "cad");
            payload.put("email", email);
            Log.d("Checkout", "Sending to backend: " + payload);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        payButton.setEnabled(false);

        RequestBody body = RequestBody.create(payload.toString(), JSON);

        String url = BACKEND_BASE_URL + "/create-payment-intent";
        Log.d("Checkout", "Request URL: " + url);

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("Checkout", "HTTP failure", e);
                runOnUiThread(() -> {
                    payButton.setEnabled(true);
                    Toast.makeText(
                            CheckoutActivity.this,
                            "Error contacting payment server: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String bodyString = response.body() != null ? response.body().string() : "";
                Log.d("Checkout", "Backend response code=" + response.code()
                        + ", body=" + bodyString);

                if (!response.isSuccessful()) {
                    runOnUiThread(() -> {
                        payButton.setEnabled(true);
                        Toast.makeText(
                                CheckoutActivity.this,
                                "Payment server error: " + response.code(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
                    return;
                }

                try {
                    JSONObject json = new JSONObject(bodyString);
                    paymentIntentClientSecret = json.getString("clientSecret");
                    String publishableKey = json.getString("publishableKey");

                    PaymentConfiguration.init(
                            getApplicationContext(),
                            publishableKey
                    );

                    runOnUiThread(() -> {
                        payButton.setEnabled(true);
                        presentPaymentSheet();
                    });

                } catch (JSONException e) {
                    Log.e("Checkout", "JSON error: " + e.getMessage());
                    runOnUiThread(() -> {
                        payButton.setEnabled(true);
                        Toast.makeText(
                                CheckoutActivity.this,
                                "Invalid response from payment server",
                                Toast.LENGTH_LONG
                        ).show();
                    });
                }
            }
        });
    }

    private void presentPaymentSheet() {
        if (paymentIntentClientSecret == null) {
            Toast.makeText(this, "Payment is not ready yet", Toast.LENGTH_SHORT).show();
            return;
        }

        PaymentSheet.Configuration config =
                new PaymentSheet.Configuration.Builder("AJIO Styles")
                        .allowsDelayedPaymentMethods(false)
                        .build();

        paymentSheet.presentWithPaymentIntent(paymentIntentClientSecret, config);
    }

    private void onPaymentSheetResult(final PaymentSheetResult paymentSheetResult) {
        if (paymentSheetResult instanceof PaymentSheetResult.Completed) {
            placeOrder();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Canceled) {
            Toast.makeText(this, "Payment canceled", Toast.LENGTH_SHORT).show();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Failed) {
            PaymentSheetResult.Failed failed =
                    (PaymentSheetResult.Failed) paymentSheetResult;
            Toast.makeText(
                    this,
                    "Payment failed: " + failed.getError().getLocalizedMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private boolean validateInputs() {
        String firstName = firstNameEditText.getText().toString().trim();
        String lastName = lastNameEditText.getText().toString().trim();
        String address = addressEditText.getText().toString().trim();
        String city = cityEditText.getText().toString().trim();
        String province = provinceEditText.getText().toString().trim();
        String postal = postalCodeEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();

        if (firstName.length() < 2) { firstNameEditText.setError("First name too short"); return false; }
        if (lastName.length() < 2) { lastNameEditText.setError("Last name too short"); return false; }
        if (address.length() < 5) { addressEditText.setError("Enter full address"); return false; }
        if (city.length() < 2) { cityEditText.setError("Enter city"); return false; }
        if (province.length() < 2) { provinceEditText.setError("Enter province/state"); return false; }
        if (!postal.matches("^[A-Za-z]\\d[A-Za-z]\\d[A-Za-z]\\d$")) {
            postalCodeEditText.setError("Use format A1A1A1"); return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Enter a valid email"); return false; }
        if (phone.length() < 10) { phoneEditText.setError("Enter valid phone"); return false; }

        return true;
    }

    private void placeOrder() {
        String firstName = firstNameEditText.getText().toString().trim();
        String lastName = lastNameEditText.getText().toString().trim();
        String address = addressEditText.getText().toString().trim();
        String apt = aptEditText.getText().toString().trim();
        String city = cityEditText.getText().toString().trim();
        String province = provinceEditText.getText().toString().trim();
        String postal = postalCodeEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String instructions = instructionsEditText.getText().toString().trim();

        double subtotal = checkoutSubtotal;
        double tax = checkoutTax;
        double total = checkoutTotal;

        List<CartItem> cartItems = CartManager.getInstance().getCartItems();
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Map<String, Object>> orderItems = new ArrayList<>();
        for (CartItem item : cartItems) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("productId", item.getProduct().getId());
            itemMap.put("name", item.getProduct().getName());
            itemMap.put("price", item.getProduct().getPrice());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("total", item.getTotalPrice());
            orderItems.add(itemMap);
        }

        Map<String, Object> order = new HashMap<>();
        order.put("firstName", firstName);
        order.put("lastName", lastName);
        order.put("address", address);
        order.put("apartment", apt);
        order.put("city", city);
        order.put("province", province);
        order.put("postalCode", postal);
        order.put("email", email);
        order.put("phone", phone);
        order.put("instructions", instructions);
        order.put("paymentMethod", "Stripe card (test)");
        order.put("cardMasked", "**** **** **** 4242");
        order.put("cardExpiry", "12/34");
        order.put("subtotal", subtotal);
        order.put("tax", tax);
        order.put("total", total);
        order.put("items", orderItems);
        order.put("createdAt", System.currentTimeMillis());

        String orderId = ordersRef.push().getKey();
        if (orderId == null) {
            Toast.makeText(this, "Error generating order ID", Toast.LENGTH_SHORT).show();
            return;
        }

        ordersRef.child(orderId)
                .setValue(order)
                .addOnSuccessListener(unused -> {
                    Intent intent = new Intent(CheckoutActivity.this, ThankYouActivity.class);
                    intent.putParcelableArrayListExtra("orderedItems", new ArrayList<>(cartItems));
                    CartManager.getInstance().clearCart();
                    Toast.makeText(this, "Order placed!", Toast.LENGTH_SHORT).show();
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Failed to save order: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show());
    }
}
