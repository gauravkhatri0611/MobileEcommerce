package com.example.project2gaurav.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.project2gaurav.R;
import com.example.project2gaurav.models.CartItem;
import com.example.project2gaurav.models.Product;

import java.util.List;

public class ThankYouItemsAdapter extends RecyclerView.Adapter<ThankYouItemsAdapter.ItemViewHolder> {

    private final Context context;
    private final List<CartItem> items;

    public ThankYouItemsAdapter(Context context, List<CartItem> items) {
        this.context = context;
        this.items = items;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.row_thank_you_item, parent, false);
        return new ItemViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        CartItem cartItem = items.get(position);
        Product p = cartItem.getProduct();

        if (p == null) return;

        holder.nameText.setText(p.getName());
        holder.qtyText.setText("Qty: " + cartItem.getQuantity());
        holder.priceText.setText(String.format("$%.2f", p.getPrice()));

        String thumbUrl = p.getImageUrl();
        if ((thumbUrl == null || thumbUrl.isEmpty())
                && p.getImageUrls() != null
                && !p.getImageUrls().isEmpty()) {
            thumbUrl = p.getImageUrls().get(0);
        }

        Glide.with(context)
                .load(thumbUrl)
                .placeholder(R.drawable.bg_image_round)
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView nameText, qtyText, priceText;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.itemImage);
            nameText = itemView.findViewById(R.id.itemName);
            qtyText = itemView.findViewById(R.id.itemQty);
            priceText = itemView.findViewById(R.id.itemPrice);
        }
    }
}
