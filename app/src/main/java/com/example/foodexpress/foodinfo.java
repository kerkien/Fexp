package com.example.foodexpress;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class foodinfo extends AppCompatActivity {
    TextView num, fooddescription, foodprice, foodname;
    ImageView foodimg;
    int i = 1;
    Button increase, decrease, addToCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_foodinfo);

        foodname = findViewById(R.id.foodname);
        fooddescription = findViewById(R.id.fooddescription);
        foodprice = findViewById(R.id.foodprice);
        foodimg = findViewById(R.id.foodimg);
        increase = findViewById(R.id.increase);
        addToCart = findViewById(R.id.addToCart);
        decrease = findViewById(R.id.decrease);
        num = findViewById(R.id.num);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Food Details");

        // Retrieve the selected food object passed from the MainActivity
        Food selectedFood = (Food) getIntent().getSerializableExtra("selectedFood");

        // Set the food details if the object is not null
        if (selectedFood != null) {
            foodname.setText(selectedFood.getName());
            fooddescription.setText(selectedFood.getDescription());
            foodprice.setText(String.format("$%.2f", selectedFood.getPrice()));

            // Set the image resource directly based on the ID
            int imageResId = selectedFood.getImageResId();
            if (imageResId != 0) {
                foodimg.setImageResource(imageResId);
            } else {
                // Fallback image in case the resource is not found
                foodimg.setImageResource(R.drawable.placeholder_food); // Ensure this image exists in your drawable folder
            }
        }

        // Handling the increment and decrement of the quantity
        increase.setOnClickListener(v -> {
            i++;
            num.setText(String.valueOf(i));
        });

        decrease.setOnClickListener(v -> {
            if (i > 1) {
                i--;
                num.setText(String.valueOf(i));
            }
        });

        // Adding the selected food to the cart
        addToCart.setOnClickListener(v -> {
            if (selectedFood != null) {
                CartItem cartItem = new CartItem(selectedFood, i);
                CartManager.addToCart(cartItem);
                Toast.makeText(foodinfo.this, "Added " + i + " " + selectedFood.getName() + " to the cart", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_cart) {
            Intent intent = new Intent(foodinfo.this, CheckOut.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_favorite) {
            // Handle favorite action if needed
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
