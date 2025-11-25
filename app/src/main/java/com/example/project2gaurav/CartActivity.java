package com.example.project2gaurav;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.project2gaurav.adapters.CartAdapter;
import com.example.project2gaurav.cart.CartManager;
import com.example.project2gaurav.models.CartItem;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartChangedListener {

    private androidx.recyclerview.widget.RecyclerView recyclerView;
    private TextView subtotalTextView, taxTextView, totalTextView;
    private Button checkoutButton, browseProductsButton;
    private CartAdapter adapter;
    private List<CartItem> cartItems;
    private LinearLayout emptyLayout;

    private ImageView backIcon, logoutIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        backIcon = findViewById(R.id.backIcon);
        logoutIcon = findViewById(R.id.logoutIcon);

        recyclerView = findViewById(R.id.cartRecyclerView);
        subtotalTextView = findViewById(R.id.subtotalTextView);
        taxTextView = findViewById(R.id.taxTextView);
        totalTextView = findViewById(R.id.totalTextView);
        checkoutButton = findViewById(R.id.checkoutButton);
        emptyLayout = findViewById(R.id.cartEmptyLayout);
        browseProductsButton = findViewById(R.id.browseProductsButton);

        cartItems = CartManager.getInstance().getCartItems();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(cartItems, this);
        recyclerView.setAdapter(adapter);

        updateTotals();
        updateEmptyState();

        backIcon.setOnClickListener(v -> onBackPressed());

        logoutIcon.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(CartActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        checkoutButton.setOnClickListener(v ->
                startActivity(new Intent(CartActivity.this, CheckoutActivity.class)));

        browseProductsButton.setOnClickListener(v -> {
            Intent intent = new Intent(CartActivity.this, ProductActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void updateTotals() {
        double subtotal = CartManager.getInstance().getSubtotal();
        double tax = CartManager.getInstance().getTax();
        double total = CartManager.getInstance().getTotal();

        subtotalTextView.setText(String.format("Subtotal: $%.2f", subtotal));
        taxTextView.setText(String.format("Tax: $%.2f", tax));
        totalTextView.setText(String.format("Total: $%.2f", total));
    }

    private void updateEmptyState() {
        if (cartItems == null || cartItems.isEmpty()) {
            emptyLayout.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            checkoutButton.setEnabled(false);
        } else {
            emptyLayout.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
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
