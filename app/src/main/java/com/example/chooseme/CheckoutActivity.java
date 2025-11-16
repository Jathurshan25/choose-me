package com.example.chooseme;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private TextView cartItemsTextView;
    private TextView deliveryTextView;
    private TextView totalTextView;
    private RadioGroup paymentRadioGroup;
    private Button payButton;
    private DatabaseReference cartRef;
    private DatabaseReference ordersRef;
    private DatabaseReference customerOrdersRef;
    private String currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        cartItemsTextView = findViewById(R.id.cartItemsTextView);
        deliveryTextView = findViewById(R.id.deliveryTextView);
        totalTextView = findViewById(R.id.totalTextView);
        paymentRadioGroup = findViewById(R.id.paymentRadioGroup);
        payButton = findViewById(R.id.payButton);

        Intent intento = getIntent();

        // Retrieve the username passed from the LoginActivity
        String username = intento.getStringExtra("username");
//        intent.putExtra("username", username);
        // Initialize Firebase references
        currentUser = username;
        if (currentUser != null) {
            String customerId = currentUser;

            cartRef = FirebaseDatabase.getInstance().getReference().child("Customers").child(customerId).child("cart");

            customerOrdersRef = FirebaseDatabase.getInstance().getReference().child("Customers").child(customerId).child("orders");
        } else {
            // Handle if user is not authenticated
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            finish(); // Close activity or handle appropriately
        }

        // Retrieve cart items from Firebase
        cartRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                StringBuilder cartItemsBuilder = new StringBuilder();
                double totalAmount = 0.0;

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Product product = snapshot.getValue(Product.class);
                    if (product != null) {
                        cartItemsBuilder.append(product.getName())
                                .append(" - $")
                                .append(product.getPrice())
                                .append(" x ")
                                .append(product.getQuantity())
                                .append("\n");

                        totalAmount += product.getPrice() * product.getQuantity();
                    }
                }

                // Calculate delivery amount (example: $5.00 flat rate)
                double deliveryAmount = 5.00;
                double totalWithDelivery = totalAmount + deliveryAmount;

                // Format amounts
                DecimalFormat df = new DecimalFormat("#.##");
                String formattedDeliveryAmount = df.format(deliveryAmount);
                String formattedTotalAmount = df.format(totalWithDelivery);

                // Display cart items and amounts in TextViews
                cartItemsTextView.setText(cartItemsBuilder.toString());
                deliveryTextView.setText("Delivery Amount: $" + formattedDeliveryAmount);
                totalTextView.setText("Total Amount: $" + formattedTotalAmount);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("CheckoutActivity", "Failed to retrieve cart items", databaseError.toException());
                Toast.makeText(CheckoutActivity.this, "Failed to retrieve cart items", Toast.LENGTH_SHORT).show();
            }
        });

        // Implement payment button functionality
        payButton.setOnClickListener(v -> {
            // Get selected payment method
            int selectedId = paymentRadioGroup.getCheckedRadioButtonId();
            RadioButton selectedRadioButton = findViewById(selectedId);
            String paymentMethod = selectedRadioButton.getText().toString();

            // Example: Handle payment method selection
            if ("Cash on Delivery".equals(paymentMethod)) {
                processPaymentAndMoveToOrders("Cash on Delivery");
            } else if ("Visa Card".equals(paymentMethod)) {
                processPaymentAndMoveToOrders("Visa Card");
            } else if ("MasterCard".equals(paymentMethod)) {
                processPaymentAndMoveToOrders("MasterCard");
            } else if ("Bank Transfer".equals(paymentMethod)) {
                processPaymentAndMoveToOrders("Bank Transfer");
            }
        });
    }

    private void processPaymentAndMoveToOrders(String paymentMethod) {
        // Move items from cart to orders collection in Firebase
        cartRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Create a map to store orders
                Map<String, Object> ordersMap = new HashMap<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    String productId = snapshot.getKey();
                    Product product = snapshot.getValue(Product.class);
                    if (product != null) {
                        // Create a map for each product in the order
                        Map<String, Object> productMap = new HashMap<>();
                        productMap.put("name", product.getName());
                        productMap.put("price", product.getPrice());
                        productMap.put("quantity", product.getQuantity());

                        // Add product map to orders map
                        ordersMap.put(productId, productMap);
                    }
                }

                // Add timestamp and payment method to orders map
                Map<String, Object> orderDetails = new HashMap<>();
                orderDetails.put("timestamp", ServerValue.TIMESTAMP);
                orderDetails.put("products", ordersMap);
                orderDetails.put("paymentMethod", paymentMethod);

                // Add orders to Firebase under "orders" node for the customer
                customerOrdersRef.push().setValue(orderDetails)
                        .addOnSuccessListener(aVoid -> {
                            // Delete cart items after moving to orders
                            cartRef.removeValue()
                                    .addOnSuccessListener(aVoid1 -> {
                                        Toast.makeText(CheckoutActivity.this, "Order placed successfully", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent(CheckoutActivity.this, MyOrdersActivity.class);
                                        startActivity(intent);
                                        // Optionally, navigate to order confirmation page or main activity
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e("CheckoutActivity", "Failed to delete cart items", e);
                                        Toast.makeText(CheckoutActivity.this, "Failed to delete cart items", Toast.LENGTH_SHORT).show();
                                    });
                        })
                        .addOnFailureListener(e -> {
                            Log.e("CheckoutActivity", "Failed to move items to orders", e);
                            Toast.makeText(CheckoutActivity.this, "Failed to place order", Toast.LENGTH_SHORT).show();
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("CheckoutActivity", "Failed to retrieve cart items", databaseError.toException());
                Toast.makeText(CheckoutActivity.this, "Failed to retrieve cart items", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
