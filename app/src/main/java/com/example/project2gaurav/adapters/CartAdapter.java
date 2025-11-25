package com.example.project2gaurav.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.project2gaurav.R;
import com.example.project2gaurav.cart.CartManager;
import com.example.project2gaurav.models.CartItem;
import com.example.project2gaurav.models.Product;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnCartChangedListener {
        void onCartChanged();
    }

    private Context context;
    private List<CartItem> items;
    private OnCartChangedListener listener;

    public CartAdapter(List<CartItem> items, OnCartChangedListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.row_cart_item, parent, false);   // ⬅ uses row_cart_item.xml
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {

        CartItem cartItem = items.get(position);
        Product product = cartItem.getProduct();

        holder.name.setText(product.getName());
        holder.price.setText(String.format("$%.2f", product.getPrice()));
        holder.qtyText.setText(String.valueOf(cartItem.getQuantity()));

        String thumbUrl = product.getImageUrl();
        if ((thumbUrl == null || thumbUrl.isEmpty())
                && product.getImageUrls() != null
                && !product.getImageUrls().isEmpty()) {
            thumbUrl = product.getImageUrls().get(0);
        }

        Glide.with(context)
                .load(thumbUrl)
                .placeholder(R.drawable.bg_image_round)
                .into(holder.image);

        holder.btnMinus.setOnClickListener(v -> {
            int adapterPos = holder.getBindingAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;

            CartItem item = items.get(adapterPos);
            Product p = item.getProduct();
            int qty = item.getQuantity();

            if (qty > 1) {
                int newQty = qty - 1;
                item.setQuantity(newQty);
                CartManager.getInstance().updateQuantity(p, newQty);
            } else {
                CartManager.getInstance().removeItem(p);
            }

            notifyDataSetChanged();
            if (listener != null) listener.onCartChanged();
        });

        holder.btnPlus.setOnClickListener(v -> {
            int adapterPos = holder.getBindingAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;

            CartItem item = items.get(adapterPos);
            Product p = item.getProduct();
            int qty = item.getQuantity() + 1;

            item.setQuantity(qty);
            CartManager.getInstance().updateQuantity(p, qty);

            notifyDataSetChanged();
            if (listener != null) listener.onCartChanged();
        });

        holder.btnDelete.setOnClickListener(v -> {
            int adapterPos = holder.getBindingAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;

            CartItem item = items.get(adapterPos);
            Product p = item.getProduct();

            CartManager.getInstance().removeItem(p);
            notifyDataSetChanged();
            if (listener != null) listener.onCartChanged();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, price, qtyText;
        ImageButton btnMinus, btnPlus, btnDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.cartItemImage);
            name = itemView.findViewById(R.id.cartItemName);
            price = itemView.findViewById(R.id.cartItemPrice);
            qtyText = itemView.findViewById(R.id.cartItemQty);
            btnMinus = itemView.findViewById(R.id.btnCartMinus);
            btnPlus = itemView.findViewById(R.id.btnCartPlus);
            btnDelete = itemView.findViewById(R.id.btnDeleteItem);
        }
    }
}
