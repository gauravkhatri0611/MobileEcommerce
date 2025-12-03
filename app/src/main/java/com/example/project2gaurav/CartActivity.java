package com.example.project2gaurav;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project2gaurav.adapters.CartAdapter;
import com.example.project2gaurav.cart.CartManager;
import com.example.project2gaurav.models.CartItem;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartChangedListener {

    private static final double TAX_RATE = 0.13;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private RecyclerView cartRecyclerView;
    private LinearLayout cartEmptyLayout, cartContentLayout;

    private Button checkoutButton;
    private Button browseProductsButton;
    private Button btnViewAllProducts;
    private Button btnApplyPromo;
    private EditText editPromoCode;
    private Switch switchDonate;

    private TextView subtotalTextView, taxTextView, totalTextView;

    private CartAdapter adapter;
    private List<CartItem> cartItems;

    private boolean promoApplied = false;
    private boolean donateRoundUp = false;

    // 🔹 These will hold the final values shown in the Cart (after promo + donate)
    private double currentSubtotal = 0.0;
    private double currentTax = 0.0;
    private double currentTotal = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        drawerLayout = findViewById(R.id.cartDrawerLayout);
        navigationView = findViewById(R.id.navigationViewCart);

        ImageButton menuIcon = findViewById(R.id.menuIcon);
        ImageButton logoutIcon = findViewById(R.id.logoutIcon);

        menuIcon.setOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START));

        logoutIcon.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(CartActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        navigationView.setCheckedItem(R.id.nav_cart);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_products) {
                startActivity(new Intent(CartActivity.this, ProductActivity.class));
            } else if (id == R.id.nav_cart) {
                // already here
            } else if (id == R.id.nav_checkout) {
                startActivity(new Intent(CartActivity.this, CheckoutActivity.class));
            } else if (id == R.id.nav_logout) {
                FirebaseAuth.getInstance().signOut();
                Intent i = new Intent(CartActivity.this, LoginActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        cartEmptyLayout = findViewById(R.id.cartEmptyLayout);
        cartContentLayout = findViewById(R.id.cartContentLayout);

        cartRecyclerView = findViewById(R.id.cartRecyclerView);

        browseProductsButton = findViewById(R.id.browseProductsButton);
        btnViewAllProducts = findViewById(R.id.btnViewAllProducts);
        btnApplyPromo = findViewById(R.id.btnApplyPromo);
        editPromoCode = findViewById(R.id.editPromoCode);
        switchDonate = findViewById(R.id.switchDonate);

        subtotalTextView = findViewById(R.id.subtotalTextView);
        taxTextView = findViewById(R.id.taxTextView);
        totalTextView = findViewById(R.id.totalTextView);
        checkoutButton = findViewById(R.id.checkoutButton);

        cartItems = CartManager.getInstance().getCartItems();
        cartRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(cartItems, this);
        cartRecyclerView.setAdapter(adapter);

        View.OnClickListener goToProducts = v -> {
            Intent intent = new Intent(CartActivity.this, ProductActivity.class);
            startActivity(intent);
            finish();
        };
        browseProductsButton.setOnClickListener(goToProducts);
        btnViewAllProducts.setOnClickListener(goToProducts);

        btnApplyPromo.setOnClickListener(v -> {
            String code = editPromoCode.getText().toString().trim();
            if (code.isEmpty()) {
                promoApplied = false;
                Toast.makeText(this, "Enter a promo code", Toast.LENGTH_SHORT).show();
            } else if (code.equalsIgnoreCase("AJIO10")) {
                promoApplied = true;
                Toast.makeText(this, "Coupon applied: 10% off subtotal", Toast.LENGTH_SHORT).show();
            } else {
                promoApplied = false;
                Toast.makeText(this, "Invalid code", Toast.LENGTH_SHORT).show();
            }
            updateTotals();
        });

        switchDonate.setOnCheckedChangeListener((buttonView, isChecked) -> {
            donateRoundUp = isChecked;
            updateTotals();
        });

        // 🔹 Pass the final computed values to Checkout
        checkoutButton.setOnClickListener(v -> {
            Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
            intent.putExtra("subtotal", currentSubtotal);
            intent.putExtra("tax", currentTax);
            intent.putExtra("total", currentTotal);
            intent.putExtra("promoApplied", promoApplied);
            intent.putExtra("donateRoundUp", donateRoundUp);
            startActivity(intent);
        });

        updateTotals();
        updateEmptyState();
    }

    private void updateTotals() {
        double subtotal = CartManager.getInstance().getSubtotal();

        if (promoApplied) {
            subtotal = subtotal * 0.9; // 10% off
        }

        double tax = subtotal * TAX_RATE;
        double total = subtotal + tax;

        if (donateRoundUp) {
            total = Math.ceil(total);
        }

        // 🔹 Save current values so we can send them to Checkout
        currentSubtotal = subtotal;
        currentTax = tax;
        currentTotal = total;

        subtotalTextView.setText(String.format("$%.2f", subtotal));
        taxTextView.setText(String.format("$%.2f", tax));
        totalTextView.setText(String.format("$%.2f", total));
    }

    private void updateEmptyState() {
        if (cartItems == null || cartItems.isEmpty()) {
            cartEmptyLayout.setVisibility(View.VISIBLE);
            cartContentLayout.setVisibility(View.GONE);
            checkoutButton.setEnabled(false);
        } else {
            cartEmptyLayout.setVisibility(View.GONE);
            cartContentLayout.setVisibility(View.VISIBLE);
            checkoutButton.setEnabled(true);
        }
    }

    @Override
    public void onCartChanged() {
        updateTotals();
        updateEmptyState();
        adapter.notifyDataSetChanged();
    }
}
