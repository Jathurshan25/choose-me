package com.example.chooseme;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<Product> productList;
    private DatabaseReference cartRef;

    // Updated constructor to accept username
    public CartAdapter(List<Product> productList, String username) {
        this.productList = productList;
        this.cartRef = FirebaseDatabase.getInstance().getReference().child("Customers").child(username).child("cart");
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart_product, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.productNameTextView.setText(product.getName());
        holder.productDescriptionTextView.setText(product.getDescription());
        holder.productPriceTextView.setText(String.format("$%.2f", product.getPrice()));
        holder.productImageView.setImageResource(product.getImageResource());
        holder.productQuantityTextView.setText(String.valueOf(product.getQuantity()));

        holder.orderIdTextView.setText(String.valueOf("Order ID:" + product.getOrderId()));

        holder.incrementButton.setOnClickListener(v -> updateQuantity(holder, product, 1));
        holder.decrementButton.setOnClickListener(v -> updateQuantity(holder, product, -1));

        holder.deleteButton.setOnClickListener(v -> deleteProduct(holder, product));
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    private void updateQuantity(CartViewHolder holder, Product product, int delta) {
        int newQuantity = product.getQuantity() + delta;
        if (newQuantity < 1) {
            Toast.makeText(holder.itemView.getContext(), "Quantity can't be less than 1", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(holder.itemView.getContext(), "Quantity updated", Toast.LENGTH_SHORT).show();
        product.setQuantity(newQuantity);

        cartRef.child(product.getOrderId()).child("quantity").setValue(newQuantity);
        holder.productQuantityTextView.setText(String.valueOf(newQuantity));
    }

    private void deleteProduct(CartViewHolder holder, Product product) {
        // Remove product from Firebase
        cartRef.child(product.getOrderId()).removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Remove product from local list
                        productList.remove(product);
                        notifyDataSetChanged();
                        Toast.makeText(holder.itemView.getContext(), "Product deleted from cart", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(holder.itemView.getContext(), "Failed to delete product from cart", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {

        TextView productNameTextView;
        TextView productDescriptionTextView;
        TextView productPriceTextView;
        ImageView productImageView;
        TextView productQuantityTextView, orderIdTextView;
        Button incrementButton;
        Button decrementButton;
        Button deleteButton;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            productNameTextView = itemView.findViewById(R.id.productNameTextView);
            productDescriptionTextView = itemView.findViewById(R.id.productDescriptionTextView);
            productPriceTextView = itemView.findViewById(R.id.productPriceTextView);
            productImageView = itemView.findViewById(R.id.productImageView);
            productQuantityTextView = itemView.findViewById(R.id.productQuantityTextView);
            orderIdTextView = itemView.findViewById(R.id.orderIdTextView);
            incrementButton = itemView.findViewById(R.id.incrementButton);
            decrementButton = itemView.findViewById(R.id.decrementButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
