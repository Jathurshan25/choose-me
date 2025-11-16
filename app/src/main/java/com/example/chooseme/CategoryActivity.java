package com.example.chooseme;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CategoryActivity extends AppCompatActivity {

        private DatabaseReference cartRef;
        private List<Product> originalProductList;
        private LinearLayout productContainer;
        private EditText searchEditText;
        private TextView sptextView;
        private SpeechRecognizer speechRecognizer;
        private Intent speechRecognizerIntent;
        private static final int REQUEST_RECORD_AUDIO_PERMISSION = 1;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
                super.onCreate(savedInstanceState);
                setContentView(R.layout.activity_category);
//speech 2 txt

                sptextView = findViewById(R.id.sptextView);
                Button startButton = findViewById(R.id.spbutton);

                // Initialize speech recognizer
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
                speechRecognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());

                startButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                                if (isPermissionGranted()) {
                                        startSpeechRecognition();
                                } else {
                                        requestPermission();
                                }
                        }
                });

                // Set up speech recognizer listener
                speechRecognizer.setRecognitionListener(new RecognitionListener() {
                        @Override
                        public void onReadyForSpeech(Bundle params) {
                                sptextView.setText("Listening...");
                        }

                        @Override
                        public void onBeginningOfSpeech() {}

                        @Override
                        public void onRmsChanged(float rmsdB) {}

                        @Override
                        public void onBufferReceived(byte[] buffer) {}

                        @Override
                        public void onEndOfSpeech() {}

                        @Override
                        public void onError(int error) {
                                sptextView.setText("Error: " + error);
                        }

                        @Override
                        public void onResults(Bundle results) {
                                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                                if (matches != null && !matches.isEmpty()) {
                                        String recognizedText = matches.get(0);
                                        searchEditText.setText(recognizedText);
                                }
                        }

                        @Override
                        public void onPartialResults(Bundle partialResults) {}

                        @Override
                        public void onEvent(int eventType, Bundle params) {}
                });
                // s2t end
                Intent intento = getIntent();

                // Retrieve the username passed from the LoginActivity
                String username = intento.getStringExtra("username");
//                intent.putExtra("username", username);
                String customerId = username; // Replace with your actual customer ID
                cartRef = FirebaseDatabase.getInstance().getReference().child("Customers").child(customerId).child("cart");

                String category = getIntent().getStringExtra("CATEGORY");

                // Get products for the selected category
                originalProductList = getProductsForCategory(category);

                productContainer = findViewById(R.id.productContainer);
                searchEditText = findViewById(R.id.searchEditText);

                // Initialize product list with all products initially
                displayProducts(originalProductList);

                // Implement search functionality
                searchEditText.addTextChangedListener(new TextWatcher() {
                        @Override
                        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                                // No implementation needed
                        }

                        @Override
                        public void onTextChanged(CharSequence s, int start, int before, int count) {
                                // Filter products based on search query
                                filterProducts(s.toString());
                        }

                        @Override
                        public void afterTextChanged(Editable s) {
                                // No implementation needed
                        }
                });
        }
//s2t
@Override
protected void onDestroy() {
        super.onDestroy();
        if (speechRecognizer != null) {
                speechRecognizer.destroy();
        }
}

        private void startSpeechRecognition() {
                speechRecognizer.startListening(speechRecognizerIntent);
        }

        private boolean isPermissionGranted() {
                return ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO)
                        == PackageManager.PERMISSION_GRANTED;
        }

        private void requestPermission() {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.RECORD_AUDIO},
                        REQUEST_RECORD_AUDIO_PERMISSION);
        }

        @Override
        public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
                super.onRequestPermissionsResult(requestCode, permissions, grantResults);
                switch (requestCode) {
                        case REQUEST_RECORD_AUDIO_PERMISSION:
                                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                                        startSpeechRecognition();
                                } else {
                                        Toast.makeText(this, "Permission Denied! App cannot function properly.", Toast.LENGTH_SHORT).show();
                                }
                                break;
                }
        }
        //s2t
        private void displayProducts(List<Product> productList) {
                // Clear previous product views
                productContainer.removeAllViews();

                // Inflate product items dynamically
                LayoutInflater inflater = LayoutInflater.from(this);
                for (Product product : productList) {
                        // Inflate product item layout
                        View productItemLayout = inflater.inflate(R.layout.item_product_linear, productContainer, false);

                        // Bind data to views
                        ImageView productImageView = productItemLayout.findViewById(R.id.productImageView);
                        TextView productNameTextView = productItemLayout.findViewById(R.id.productNameTextView);
                        TextView productDescriptionTextView = productItemLayout.findViewById(R.id.productDescriptionTextView);
                        TextView productPriceTextView = productItemLayout.findViewById(R.id.productPriceTextView);
                        Button addToCartButton = productItemLayout.findViewById(R.id.addToCartButton);

                        productImageView.setImageResource(product.getImageResource());
                        productNameTextView.setText(product.getName());
                        productDescriptionTextView.setText(product.getDescription());
                        productPriceTextView.setText(String.format("$%.2f", product.getPrice()));

                        addToCartButton.setOnClickListener(v -> {
                                addToCart(product);
                                Toast.makeText(CategoryActivity.this, "Added to cart", Toast.LENGTH_SHORT).show();
                        });

                        // Add the inflated layout to the container
                        productContainer.addView(productItemLayout);
                }
        }

        private void filterProducts(String query) {
                List<Product> filteredList = new ArrayList<>();
                for (Product product : originalProductList) {
                        // Filter products by name (case-insensitive)
                        if (product.getName().toLowerCase().contains(query.toLowerCase())) {
                                filteredList.add(product);
                        }
                }
                // Update displayed products with filtered list
                displayProducts(filteredList);
        }

        private List<Product> getProductsForCategory(String category) {
                // Implement your logic to fetch products based on category from Firebase or local data
                // This is a mock example
                return ProductMockData.getProducts(category);
        }

        private void addToCart(Product product) {
                // Generate a unique ID for the order
                String orderId = cartRef.push().getKey();

                // Set the order ID and minimum quantity for the product
                product.setOrderId(orderId);
                product.setQuantity(1);

                // Add the product to the cart in Firebase
                cartRef.child(orderId).setValue(product);
        }
}
