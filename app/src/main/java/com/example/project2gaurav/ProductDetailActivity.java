package com.example.project2gaurav;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.project2gaurav.adapters.ImageSliderAdapter;
import com.example.project2gaurav.cart.CartManager;
import com.example.project2gaurav.models.CartItem;
import com.example.project2gaurav.models.Product;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class ProductDetailActivity extends AppCompatActivity {

    // Header
    private ImageButton backIcon, logoutIcon;
    private TextView headerTitle;

    private FrameLayout cartContainer;
    private ImageView cartIcon;
    private TextView cartBadgeText;
    private int cartCount = 0;

    private ViewPager2 imageViewPager;
    private TabLayout imageTabLayout;
    private TextView nameTextView, priceTextView, descriptionTextView;

    private TextView quantityTextView;
    private ImageButton btnPlusDetail, btnMinusDetail;

    private Button addToCartButton, goToCartButton;

    private Product product;
    private ImageSliderAdapter imageSliderAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        backIcon = findViewById(R.id.backIcon);
        logoutIcon = findViewById(R.id.logoutIcon);
        headerTitle = findViewById(R.id.headerTitle);
        headerTitle.setText("Product Details");

        backIcon.setOnClickListener(v -> onBackPressed());

        logoutIcon.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(ProductDetailActivity.this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        cartContainer = findViewById(R.id.cartContainer);
        cartIcon = findViewById(R.id.cartIcon);
        cartBadgeText = findViewById(R.id.cartBadgeText);

        cartContainer.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailActivity.this, CartActivity.class);
            startActivity(intent);
        });

        imageViewPager = findViewById(R.id.imageViewPager);
        imageTabLayout = findViewById(R.id.imageTabLayout);
        nameTextView = findViewById(R.id.detailNameTextView);
        priceTextView = findViewById(R.id.detailPriceTextView);
        descriptionTextView = findViewById(R.id.detailDescriptionTextView);

        quantityTextView = findViewById(R.id.quantityTextView);
        btnPlusDetail = findViewById(R.id.btnPlusDetail);
        btnMinusDetail = findViewById(R.id.btnMinusDetail);

        addToCartButton = findViewById(R.id.addToCartDetailButton);
        goToCartButton = findViewById(R.id.goToCartButton);

        product = getIntent().getParcelableExtra("product");
        if (product == null) {
            finish();
            return;
        }

        nameTextView.setText(product.getName());
        priceTextView.setText(String.format("$%.2f", product.getPrice()));
        descriptionTextView.setText(product.getDescription());

        List<String> images = new ArrayList<>();
        if (product.getImageUrls() != null && !product.getImageUrls().isEmpty()) {
            images.addAll(product.getImageUrls());
        } else if (!TextUtils.isEmpty(product.getImageUrl())) {
            images.add(product.getImageUrl());
        }

        imageSliderAdapter = new ImageSliderAdapter(this, images);
        imageViewPager.setAdapter(imageSliderAdapter);

        new TabLayoutMediator(imageTabLayout, imageViewPager,
                (tab, position) -> { /* dots only */ }).attach();

        quantityTextView.setText("1");

        btnPlusDetail.setOnClickListener(v -> {
            int qty = getQuantity();
            qty++;
            quantityTextView.setText(String.valueOf(qty));
        });

        btnMinusDetail.setOnClickListener(v -> {
            int qty = getQuantity();
            if (qty > 1) {
                qty--;
                quantityTextView.setText(String.valueOf(qty));
            }
        });

        addToCartButton.setOnClickListener(v -> {
            int qty = getQuantity();
            if (qty <= 0) {
                Toast.makeText(this, "Enter a valid quantity", Toast.LENGTH_SHORT).show();
            } else {
                CartManager.getInstance().addToCart(product, qty);
                cartCount = getCurrentCartCount();
                updateCartBadge();
                Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
            }
        });

        goToCartButton.setOnClickListener(v -> {
            int qty = getQuantity();
            if (qty > 0) {
                CartManager.getInstance().addToCart(product, qty);
            }
            startActivity(new Intent(ProductDetailActivity.this, CartActivity.class));
        });

        cartCount = getCurrentCartCount();
        updateCartBadge();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cartCount = getCurrentCartCount();
        updateCartBadge();
    }


    private int getQuantity() {
        String q = quantityTextView.getText().toString().trim();
        if (TextUtils.isEmpty(q)) return 0;
        try {
            return Integer.parseInt(q);
        } catch (NumberFormatException e) {
            return 0;
        }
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
            cartBadgeText.setVisibility(android.view.View.GONE);
        } else {
            cartBadgeText.setVisibility(android.view.View.VISIBLE);
            cartBadgeText.setText(String.valueOf(cartCount));
        }
    }
}
