package com.example.project2gaurav;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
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

    private ImageButton backIcon, logoutIcon;
    private TextView headerTitle;

    private FrameLayout cartContainer;
    private ImageView cartIcon;
    private TextView cartBadgeText;

    private ViewPager2 imageViewPager;
    private TabLayout imageTabLayout;
    private TextView nameTextView, priceTextView, descriptionTextView,
            shortDescriptionTextView, readMoreTextView, detailExtraBody;
    private TextView quantityTextView;
    private ImageButton btnPlusDetail, btnMinusDetail;
    private Button addToCartButton, goToCartButton;

    private Product product;
    private ImageSliderAdapter imageSliderAdapter;

    private String fullDescription = "";
    private boolean isDescriptionExpanded = false;
    private int cartCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#FFE4F0"));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = window.getDecorView();
            decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        backIcon = findViewById(R.id.backIcon);
        logoutIcon = findViewById(R.id.logoutIcon);
        headerTitle = findViewById(R.id.headerTitle);
        if (headerTitle != null) {
            headerTitle.setText("Product details");
        }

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

        cartContainer.setOnClickListener(v ->
                startActivity(new Intent(ProductDetailActivity.this, CartActivity.class)));

        imageViewPager = findViewById(R.id.imageViewPager);
        imageTabLayout = findViewById(R.id.imageTabLayout);
        nameTextView = findViewById(R.id.detailNameTextView);
        priceTextView = findViewById(R.id.detailPriceTextView);
        descriptionTextView = findViewById(R.id.detailDescriptionTextView);
        shortDescriptionTextView = findViewById(R.id.detailShortDescTextView);
        readMoreTextView = findViewById(R.id.readMoreTextView);
        detailExtraBody = findViewById(R.id.detailExtraBody);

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

        if (!TextUtils.isEmpty(product.getShortDescription())) {
            shortDescriptionTextView.setText(product.getShortDescription());
            shortDescriptionTextView.setVisibility(View.VISIBLE);
        } else {
            shortDescriptionTextView.setVisibility(View.GONE);
        }

        fullDescription = product.getDescription() == null ? "" : product.getDescription();
        descriptionTextView.setText(fullDescription);

        descriptionTextView.setMaxLines(4);
        descriptionTextView.setEllipsize(TextUtils.TruncateAt.END);

        if (fullDescription.length() < 120) {
            readMoreTextView.setVisibility(View.GONE);
        } else {
            readMoreTextView.setVisibility(View.VISIBLE);
        }

        readMoreTextView.setOnClickListener(v -> toggleDescription());

        if (!TextUtils.isEmpty(product.getExtraDetails())) {
            detailExtraBody.setText(product.getExtraDetails());
        } else {
            String fallback = "";
            if (!TextUtils.isEmpty(product.getShortDescription())) {
                fallback = "• " + product.getShortDescription() + "\n";
            }
            fallback += "• Great choice for everyday wear.\n"
                    + "• Pair with your favourite pieces to complete the look.";
            detailExtraBody.setText(fallback);
        }

        List<String> images = new ArrayList<>();
        if (product.getImageUrls() != null && !product.getImageUrls().isEmpty()) {
            images.addAll(product.getImageUrls());
        } else if (!TextUtils.isEmpty(product.getImageUrl())) {
            images.add(product.getImageUrl());
        }

        imageSliderAdapter = new ImageSliderAdapter(this, images);
        imageViewPager.setAdapter(imageSliderAdapter);

        new TabLayoutMediator(imageTabLayout, imageViewPager,
                (tab, position) -> {
                }).attach();

        setupSmallDots();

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

    private void setupSmallDots() {
        int tabCount = imageTabLayout.getTabCount();
        for (int i = 0; i < tabCount; i++) {
            TabLayout.Tab tab = imageTabLayout.getTabAt(i);
            if (tab != null) {
                View dot = new View(this);
                int size = (int) (8 * getResources().getDisplayMetrics().density);
                TabLayout.LayoutParams lp =
                        new TabLayout.LayoutParams(size, size);
                lp.setMargins(size / 4, 0, size / 4, 0);
                dot.setLayoutParams(lp);
                dot.setBackgroundResource(i == 0 ? R.drawable.dot_active : R.drawable.dot_inactive);
                tab.setCustomView(dot);
            }
        }

        imageViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                int count = imageTabLayout.getTabCount();
                for (int i = 0; i < count; i++) {
                    TabLayout.Tab tab = imageTabLayout.getTabAt(i);
                    if (tab != null && tab.getCustomView() != null) {
                        tab.getCustomView().setBackgroundResource(
                                i == position ? R.drawable.dot_active : R.drawable.dot_inactive
                        );
                    }
                }
            }
        });
    }

    private void toggleDescription() {
        if (isDescriptionExpanded) {
            descriptionTextView.setMaxLines(4);
            descriptionTextView.setEllipsize(TextUtils.TruncateAt.END);
            readMoreTextView.setText("Read more");
            isDescriptionExpanded = false;
        } else {
            descriptionTextView.setMaxLines(Integer.MAX_VALUE);
            descriptionTextView.setEllipsize(null);
            readMoreTextView.setText("Read less");
            isDescriptionExpanded = true;
        }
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
            cartBadgeText.setVisibility(View.GONE);
        } else {
            cartBadgeText.setVisibility(View.VISIBLE);
            cartBadgeText.setText(String.valueOf(cartCount));
        }
    }
}
