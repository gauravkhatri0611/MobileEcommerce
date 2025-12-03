package com.example.project2gaurav;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.facebook.shimmer.ShimmerFrameLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.project2gaurav.adapters.BannerAdapter;
import com.example.project2gaurav.adapters.ProductAdapter;
import com.example.project2gaurav.cart.CartManager;
import com.example.project2gaurav.models.CartItem;
import com.example.project2gaurav.models.Product;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ProductActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private final List<Product> allProducts = new ArrayList<>();
    private final List<Product> displayedProducts = new ArrayList<>();
    private DatabaseReference productsRef;

    private TextView cartBadgeText;
    private int cartCount = 0;

    // Search + empty state
    private EditText searchEditText;
    private TextView noResultsText;
    private ImageView noResultsImage;
    private View emptyStateLayout;

    private ViewPager2 bannerViewPager;
    private BannerAdapter bannerAdapter;
    private final List<String> bannerImages = new ArrayList<>();
    private DatabaseReference bannersRef;
    private ShimmerFrameLayout bannerShimmer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        navigationView.setCheckedItem(R.id.nav_products);

        ImageButton menuIcon = findViewById(R.id.menuIcon);
        ImageButton logoutIcon = findViewById(R.id.logoutIcon);
        FrameLayout cartContainer = findViewById(R.id.cartContainer);
        cartBadgeText = findViewById(R.id.cartBadgeText);

        menuIcon.setOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START));

        logoutIcon.setOnClickListener(v -> performLogout());

        cartContainer.setOnClickListener(v ->
                startActivity(new Intent(ProductActivity.this, CartActivity.class)));

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_products) {
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(ProductActivity.this, CartActivity.class));
            } else if (id == R.id.nav_checkout) {
                startActivity(new Intent(ProductActivity.this, CheckoutActivity.class));
            } else if (id == R.id.nav_logout) {
                performLogout();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        searchEditText = findViewById(R.id.searchInput);
        noResultsText = findViewById(R.id.noResultsText);
        noResultsImage = findViewById(R.id.noResultsImage);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);

        bannerViewPager = findViewById(R.id.bannerViewPager);
        bannerShimmer = findViewById(R.id.bannerShimmer);

        bannerAdapter = new BannerAdapter(this, bannerImages);
        bannerViewPager.setAdapter(bannerAdapter);

        recyclerView = findViewById(R.id.productsRecyclerView);
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setHasFixedSize(true);

        int orientation = getResources().getConfiguration().orientation;
        int spanCount = (orientation == Configuration.ORIENTATION_LANDSCAPE) ? 1 : 2;
        recyclerView.setLayoutManager(new GridLayoutManager(this, spanCount));

        adapter = new ProductAdapter(this, displayedProducts, product -> {
            CartManager.getInstance().addToCart(product, 1);
            cartCount = getCurrentCartCount();
            updateCartBadge();
            Toast.makeText(ProductActivity.this,
                    product.getName() + " added to cart",
                    Toast.LENGTH_SHORT).show();
        });
        recyclerView.setAdapter(adapter);

        productsRef = FirebaseDatabase.getInstance().getReference("products");
        bannersRef = FirebaseDatabase.getInstance().getReference("banners");

        cartCount = getCurrentCartCount();
        updateCartBadge();

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        loadProducts();
        loadBanners();
    }

    private void performLogout() {
        FirebaseAuth.getInstance().signOut();
        Intent i = new Intent(ProductActivity.this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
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
    private void loadProducts() {
        productsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allProducts.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Product p = child.getValue(Product.class);
                    if (p != null) {
                        p.setId(child.getKey());
                        allProducts.add(p);
                    }
                }
                applyFilter(searchEditText.getText().toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProductActivity.this,
                        "Error loading products: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void applyFilter(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        displayedProducts.clear();

        if (q.isEmpty()) {
            displayedProducts.addAll(allProducts);
        } else {
            for (Product p : allProducts) {
                if (p.getName() != null &&
                        p.getName().toLowerCase().contains(q)) {
                    displayedProducts.add(p);
                }
            }
        }

        adapter.notifyDataSetChanged();

        if (displayedProducts.isEmpty()) {
            if (emptyStateLayout != null) {
                emptyStateLayout.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }

            if (noResultsText != null) {
                noResultsText.setVisibility(View.VISIBLE);
            }
            if (noResultsImage != null) {
                noResultsImage.setVisibility(View.VISIBLE);
            }
        } else {
            recyclerView.setVisibility(View.VISIBLE);

            if (emptyStateLayout != null) {
                emptyStateLayout.setVisibility(View.GONE);
            }
            if (noResultsText != null) {
                noResultsText.setVisibility(View.GONE);
            }
            if (noResultsImage != null) {
                noResultsImage.setVisibility(View.GONE);
            }
        }
    }

    private void loadBanners() {
        if (bannerShimmer != null) {
            bannerShimmer.setVisibility(View.VISIBLE);
            bannerShimmer.startShimmer();
        }
        if (bannerViewPager != null) {
            bannerViewPager.setVisibility(View.GONE);
        }

        bannersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                bannerImages.clear();

                for (DataSnapshot child : snapshot.getChildren()) {
                    String url = child.getValue(String.class);
                    if (url != null && !url.isEmpty()) {
                        bannerImages.add(url);
                    }
                }

                bannerAdapter.notifyDataSetChanged();

                if (bannerShimmer != null) {
                    bannerShimmer.stopShimmer();
                    bannerShimmer.setVisibility(View.GONE);
                }

                if (bannerViewPager != null) {
                    if (bannerImages.isEmpty()) {
                        bannerViewPager.setVisibility(View.GONE);
                    } else {
                        bannerViewPager.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                if (bannerShimmer != null) {
                    bannerShimmer.stopShimmer();
                    bannerShimmer.setVisibility(View.GONE);
                }
                if (bannerViewPager != null) {
                    bannerViewPager.setVisibility(View.GONE);
                }
            }
        });
    }
}
