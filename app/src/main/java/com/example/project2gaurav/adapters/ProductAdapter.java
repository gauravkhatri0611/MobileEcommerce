package com.example.project2gaurav.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.project2gaurav.ProductDetailActivity;
import com.example.project2gaurav.R;
import com.example.project2gaurav.models.Product;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductAddListener {
        void onAddToCart(Product product);
    }

    private final Context context;
    private final List<Product> productList;
    private final OnProductAddListener addListener;

    public ProductAdapter(Context context, List<Product> productList,
                          OnProductAddListener addListener) {
        this.context = context;
        this.productList = productList;
        this.addListener = addListener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product p = productList.get(position);

        holder.name.setText(p.getName());
        holder.price.setText("$" + p.getPrice());

        String tag = p.getShortDescription();
        if (tag == null || tag.trim().isEmpty()) {
            tag = "Hot pick from AJIO";
        }
        holder.tagline.setText(tag);

        Glide.with(context)
                .load(p.getImageUrl())
                .placeholder(R.drawable.banner_placeholder)
                .centerCrop()
                .into(holder.image);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra("product", p);   // Product implements Parcelable
            context.startActivity(intent);
        });

        holder.btnAddToCart.setOnClickListener(v -> {
            if (addListener != null) {
                addListener.onAddToCart(p);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, price, tagline;
        Button btnAddToCart;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.productImage);
            name = itemView.findViewById(R.id.productName);
            price = itemView.findViewById(R.id.productPrice);
            tagline = itemView.findViewById(R.id.productTagline);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
