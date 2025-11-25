package com.example.project2gaurav;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project2gaurav.adapters.ProductAdapter;
import com.example.project2gaurav.cart.CartManager;
import com.example.project2gaurav.models.CartItem;
import com.example.project2gaurav.models.Product;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ProductActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private DatabaseReference productsRef;

    private TextView cartBadgeText;
    private ImageView cartIcon;
    private int cartCount = 0;

    private ShimmerFrameLayout shimmerLayout;
    private LinearLayout emptyLayout;
    private Button refreshProductsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);

        ImageButton backIcon = findViewById(R.id.backIcon);
        ImageButton logoutIcon = findViewById(R.id.logoutIcon);
        TextView headerTitle = findViewById(R.id.headerTitle);
        headerTitle.setText("Products");

        backIcon.setOnClickListener(v -> onBackPressed());

        logoutIcon.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(ProductActivity.this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        recyclerView = findViewById(R.id.productsRecyclerView);
        cartBadgeText = findViewById(R.id.cartBadgeText);
        cartIcon = findViewById(R.id.cartIcon);
        FrameLayout cartContainer = findViewById(R.id.cartContainer);

        shimmerLayout = findViewById(R.id.shimmerLayout);
        emptyLayout = findViewById(R.id.productsEmptyLayout);
        refreshProductsButton = findViewById(R.id.refreshProductsButton);

        cartCount = getCurrentCartCount();
        updateCartBadge();

        GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
        recyclerView.setLayoutManager(layoutManager);

        adapter = new ProductAdapter(this, productList, product -> {
            CartManager.getInstance().addToCart(product, 1);
            cartCount = getCurrentCartCount();
            updateCartBadge();
            Toast.makeText(ProductActivity.this,
                    product.getName() + " added to cart",
                    Toast.LENGTH_SHORT).show();
        });
        recyclerView.setAdapter(adapter);

        cartContainer.setOnClickListener(v ->
                startActivity(new Intent(ProductActivity.this, CartActivity.class)));

        refreshProductsButton.setOnClickListener(v -> loadProducts());

        productsRef = FirebaseDatabase.getInstance().getReference("products");
        loadProducts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cartCount = getCurrentCartCount();
        updateCartBadge();
    }

    private int getCurrentCartCount() {
        int total = 0;
        for (CartItem item : CartManager.getInstance().getCartItems()) {
            total += item.getQuantity();
        }
        return total;
    }

    private void updateCartBadge() {
        if (cartCount <= 0) {
            cartBadgeText.setVisibility(View.GONE);
        } else {
            cartBadgeText.setVisibility(View.VISIBLE);
            cartBadgeText.setText(String.valueOf(cartCount));
        }
    }

    private void showShimmer(boolean show) {
        if (show) {
            shimmerLayout.setVisibility(View.VISIBLE);
            shimmerLayout.startShimmer();
            recyclerView.setVisibility(View.GONE);
            emptyLayout.setVisibility(View.GONE);
        } else {
            shimmerLayout.stopShimmer();
            shimmerLayout.setVisibility(View.GONE);
        }
    }

    private void showEmptyState(boolean show) {
        emptyLayout.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void loadProducts() {
        showShimmer(true);

        productsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                productList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Product p = child.getValue(Product.class);
                    if (p != null) {
                        p.setId(child.getKey());
                        productList.add(p);
                    }
                }
                adapter.notifyDataSetChanged();
                showShimmer(false);

                if (productList.isEmpty()) {
                    showEmptyState(true);
                } else {
                    showEmptyState(false);
                    if (productList.size() < 8) {
                        Toast.makeText(ProductActivity.this,
                                "Add at least 8 products in Realtime Database.",
                                Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                showShimmer(false);
                showEmptyState(true);
                Toast.makeText(ProductActivity.this,
                        "Error loading products: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
