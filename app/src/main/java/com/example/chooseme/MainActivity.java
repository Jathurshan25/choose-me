package com.example.chooseme;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button cartButton = findViewById(R.id.cartButton);
        Button scanbtn = findViewById(R.id.scanbtn);


        ImageButton btnPizza = findViewById(R.id.btnPizza);
        ImageButton btnBurgers = findViewById(R.id.btnBurgers);
        ImageButton btnSushi = findViewById(R.id.btnSushi);
        ImageButton btnDesserts = findViewById(R.id.btnDesserts);
        ImageButton btnDrinks = findViewById(R.id.btnDrinks);
        ImageButton btnSalads = findViewById(R.id.btnSalads);

        View.OnClickListener categoryClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, CategoryActivity.class);

                if (view.getId() == R.id.btnPizza) {
                    intent.putExtra("CATEGORY", "Pizza");
                } else if (view.getId() == R.id.btnBurgers) {
                    intent.putExtra("CATEGORY", "Burgers");
                } else if (view.getId() == R.id.btnSushi) {
                    intent.putExtra("CATEGORY", "Sushi");
                } else if (view.getId() == R.id.btnDesserts) {
                    intent.putExtra("CATEGORY", "Desserts");
                } else if (view.getId() == R.id.btnDrinks) {
                    intent.putExtra("CATEGORY", "Drinks");
                } else if (view.getId() == R.id.btnSalads) {
                    intent.putExtra("CATEGORY", "Salads");
                }
                Intent intento = getIntent();

                // Retrieve the username passed from the LoginActivity
                String username = intento.getStringExtra("username");
                intent.putExtra("username", username);
                startActivity(intent);
            }
        };

        btnPizza.setOnClickListener(categoryClickListener);
        btnBurgers.setOnClickListener(categoryClickListener);
        btnSushi.setOnClickListener(categoryClickListener);
        btnDesserts.setOnClickListener(categoryClickListener);
        btnDrinks.setOnClickListener(categoryClickListener);
        btnSalads.setOnClickListener(categoryClickListener);
        cartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intento = getIntent();

                // Retrieve the username passed from the LoginActivity
                String username = intento.getStringExtra("username");

                Intent intent = new Intent(MainActivity.this, CartActivity.class);
                intent.putExtra("username", username);
                startActivity(intent);
            }
        });
        scanbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(MainActivity.this, scan.class);

                startActivity(intent);
            }
        });
    }

}
