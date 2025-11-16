package com.example.chooseme;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class MyOrdersActivity extends AppCompatActivity {

    private ListView ordersListView;
    private DatabaseReference ordersRef;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> ordersList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);

        ordersListView = findViewById(R.id.ordersListView);
        ordersList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ordersList);
        ordersListView.setAdapter(adapter);

        String customerId = "j";
        ordersRef = FirebaseDatabase.getInstance().getReference().child("Customers").child(customerId).child("orders");


        // Retrieve orders from Firebase
        ordersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                ordersList.clear();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    String orderId = snapshot.getKey();
                    Long timestamp = snapshot.child("timestamp").getValue(Long.class);
                    String paymentMethod = snapshot.child("paymentMethod").getValue(String.class);
                    Map<String, Object> productsMap = (Map<String, Object>) snapshot.child("products").getValue();

                    if (timestamp != null && productsMap != null) {
                        StringBuilder orderDetailsBuilder = new StringBuilder();
                        orderDetailsBuilder.append("Order ID: ").append(orderId).append("\n");
                        orderDetailsBuilder.append("Date: ").append(formatDate(timestamp)).append("\n");
                        orderDetailsBuilder.append("Payment Method: ").append(paymentMethod).append("\n\n");

                        // Iterate through products in the order
                        for (Map.Entry<String, Object> entry : productsMap.entrySet()) {
                            Map<String, Object> productData = (Map<String, Object>) entry.getValue();
                            String productName = (String) productData.get("name");
                            double productPrice = (double) productData.get("price");
                            long productQuantity = (long) productData.get("quantity");

                            // Append product details to order details
                            orderDetailsBuilder.append("Product: ").append(productName).append("\n");
                            orderDetailsBuilder.append("Price: $").append(new DecimalFormat("#.##").format(productPrice)).append("\n");
                            orderDetailsBuilder.append("Quantity: ").append(productQuantity).append("\n");
                            orderDetailsBuilder.append("\n");
                        }

                        ordersList.add(orderDetailsBuilder.toString());
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("MyOrdersActivity", "Failed to retrieve orders", databaseError.toException());
                Toast.makeText(MyOrdersActivity.this, "Failed to retrieve orders", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String formatDate(Long timestamp) {
        // Convert timestamp to Date
        Date date = new Date(timestamp);

        // Format the date as you desire
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
        return sdf.format(date);
    }
}
