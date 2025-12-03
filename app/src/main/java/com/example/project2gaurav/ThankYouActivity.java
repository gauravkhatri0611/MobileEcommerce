package com.example.project2gaurav;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project2gaurav.adapters.ThankYouItemsAdapter;
import com.example.project2gaurav.models.CartItem;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

public class ThankYouActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private ImageButton menuIcon, logoutIcon;
    private TextView headerTitle;

    private ImageView successIcon;
    private TextView thankYouTitle, thankYouMessage;
    private RecyclerView itemsRecyclerView;
    private Button shopAgainButton;

    private ArrayList<CartItem> orderedItems = new ArrayList<>();
    private ThankYouItemsAdapter itemsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thank_you);

        getWindow().setStatusBarColor(Color.parseColor("#FF3264"));

        initViews();
        setupHeaderAndDrawer();
        loadOrderedItems();
        setupRecycler();
        setupButtons();
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        menuIcon = findViewById(R.id.menuIcon);
        logoutIcon = findViewById(R.id.logoutIcon);
        headerTitle = findViewById(R.id.headerTitle);

        successIcon = findViewById(R.id.successIcon);
        thankYouTitle = findViewById(R.id.thankYouTitle);
        thankYouMessage = findViewById(R.id.thankYouMessage);
        itemsRecyclerView = findViewById(R.id.itemsRecyclerView);
        shopAgainButton = findViewById(R.id.shopAgainButton);
    }

    private void setupHeaderAndDrawer() {
        headerTitle.setText("Order confirmed");

        menuIcon.setOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START));

        logoutIcon.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(ThankYouActivity.this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        navigationView.setCheckedItem(R.id.nav_checkout); // or nav_products if you prefer

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_products) {
                startActivity(new Intent(ThankYouActivity.this, ProductActivity.class));
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(ThankYouActivity.this, CartActivity.class));
            } else if (id == R.id.nav_checkout) {
                startActivity(new Intent(ThankYouActivity.this, CheckoutActivity.class));
            } else if (id == R.id.nav_logout) {
                FirebaseAuth.getInstance().signOut();
                Intent i = new Intent(ThankYouActivity.this, LoginActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            }
            drawerLayout.closeDrawers();
            return true;
        });
    }

    private void loadOrderedItems() {
        ArrayList<CartItem> fromIntent =
                getIntent().getParcelableArrayListExtra("orderedItems");
        if (fromIntent != null && !fromIntent.isEmpty()) {
            orderedItems.clear();
            orderedItems.addAll(fromIntent);
        }

        if (!orderedItems.isEmpty()) {
            thankYouTitle.setText("Thank you, your order is confirmed!");
            thankYouMessage.setText("We're getting your styles ready. " +
                    "You'll receive a confirmation email with tracking details soon.");
        } else {
            thankYouTitle.setText("Order confirmed");
            thankYouMessage.setText("Thank you for shopping with us.");
        }
    }

    private void setupRecycler() {
        itemsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        itemsAdapter = new ThankYouItemsAdapter(this, orderedItems);
        itemsRecyclerView.setAdapter(itemsAdapter);
    }

    private void setupButtons() {
        shopAgainButton.setOnClickListener(v -> {
            Intent intent = new Intent(ThankYouActivity.this, ProductActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
