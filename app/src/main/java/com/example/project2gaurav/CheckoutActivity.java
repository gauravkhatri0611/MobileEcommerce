package com.example.project2gaurav;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.project2gaurav.cart.CartManager;
import com.example.project2gaurav.models.CartItem;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private EditText firstNameEditText, lastNameEditText, addressEditText,
            postalCodeEditText, emailEditText, phoneEditText,
            cardNumberEditText, cardExpiryEditText, cvvEditText;
    private Spinner paymentSpinner;
    private Button submitOrderButton;

    private DatabaseReference ordersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        firstNameEditText = findViewById(R.id.firstNameEditText);
        lastNameEditText = findViewById(R.id.lastNameEditText);
        addressEditText = findViewById(R.id.addressEditText);
        postalCodeEditText = findViewById(R.id.postalCodeEditText);
        emailEditText = findViewById(R.id.emailCheckoutEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        paymentSpinner = findViewById(R.id.paymentMethodSpinner);
        cardNumberEditText = findViewById(R.id.cardNumberEditText);
        cardExpiryEditText = findViewById(R.id.cardExpiryEditText);
        cvvEditText = findViewById(R.id.cvvEditText);
        submitOrderButton = findViewById(R.id.submitOrderButton);

        ordersRef = FirebaseDatabase.getInstance().getReference("orders");

        String[] methods = {"Credit Card", "Debit Card", "Payment Portal"};
        paymentSpinner.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, methods));

        submitOrderButton.setOnClickListener(v -> {
            if (validateInputs()) {
                placeOrder();
            }
        });
    }

    private boolean validateInputs() {
        String firstName = firstNameEditText.getText().toString().trim();
        String lastName = lastNameEditText.getText().toString().trim();
        String address = addressEditText.getText().toString().trim();
        String postal = postalCodeEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String cardNumber = cardNumberEditText.getText().toString().trim();
        String expiry = cardExpiryEditText.getText().toString().trim();
        String cvv = cvvEditText.getText().toString().trim();

        if (firstName.length() < 2) {
            firstNameEditText.setError("First name too short");
            return false;
        }
        if (lastName.length() < 2) {
            lastNameEditText.setError("Last name too short");
            return false;
        }
        if (address.length() < 5) {
            addressEditText.setError("Enter full address");
            return false;
        }

        if (!postal.matches("^[A-Za-z]\\d[A-Za-z]\\d[A-Za-z]\\d$")) {
            postalCodeEditText.setError("Enter valid postal code (e.g., A1A1A1)");
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Enter a valid email");
            return false;
        }

        if (phone.length() < 10) {
            phoneEditText.setError("Enter valid phone (10+ digits)");
            return false;
        }

        if (!cardNumber.matches("^\\d{16}$")) {
            cardNumberEditText.setError("Card number must be 16 digits");
            return false;
        }

        if (!expiry.matches("^(0[1-9]|1[0-2])/[0-9]{2}$")) {
            cardExpiryEditText.setError("Use format MM/YY");
            return false;
        }

        if (!cvv.matches("^\\d{3}$")) {
            cvvEditText.setError("CVV must be 3 digits");
            return false;
        }

        return true;
    }

    private void placeOrder() {
        String firstName = firstNameEditText.getText().toString().trim();
        String lastName = lastNameEditText.getText().toString().trim();
        String address = addressEditText.getText().toString().trim();
        String postal = postalCodeEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String cardNumber = cardNumberEditText.getText().toString().trim();
        String expiry = cardExpiryEditText.getText().toString().trim();
        String paymentMethod = paymentSpinner.getSelectedItem().toString();

        String last4 = cardNumber.substring(12);
        String maskedCard = "**** **** **** " + last4;

        double subtotal = CartManager.getInstance().getSubtotal();
        double tax = CartManager.getInstance().getTax();
        double total = CartManager.getInstance().getTotal();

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
        order.put("postalCode", postal);
        order.put("email", email);
        order.put("phone", phone);
        order.put("paymentMethod", paymentMethod);
        order.put("cardMasked", maskedCard);
        order.put("cardExpiry", expiry);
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
                    Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show();
                    CartManager.getInstance().clearCart();
                    Intent intent = new Intent(CheckoutActivity.this, ThankYouActivity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error placing order: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }
}
