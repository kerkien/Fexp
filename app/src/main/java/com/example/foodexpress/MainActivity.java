package com.example.foodexpress;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.GridView;

import com.google.android.gms.tasks.Task;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    public static final int ADD_PRODUCT_REQUEST_CODE = 2;

    GridView foodlist;
    List<Food> foods_list = new ArrayList<>();
    CustomFoodAdapter customadapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Food Express");

        // Add sample food items
        addSampleFoods();

        // GridView and Adapter setup
        setupFoodListAdapter();
    }

    private void addSampleFoods() {
        foods_list.add(new Food("Burger", "Juicy grilled beef burger", 5.99, R.drawable.burger));
        foods_list.add(new Food("Kebab", "Spicy lamb kebab with herbs", 6.49, R.drawable.kebab));
        foods_list.add(new Food("Pizza", "Cheesy pepperoni pizza", 7.99, R.drawable.pizza));
        foods_list.add(new Food("Burrito", "Mexican burrito with beans and rice", 6.99, R.drawable.burrito));
        foods_list.add(new Food("Tacos", "Crispy tacos with beef and salsa", 5.49, R.drawable.tacos));
        foods_list.add(new Food("Sandwich", "Classic chicken sandwich", 4.99, R.drawable.sandwich));
    }

    private void setupFoodListAdapter() {
        foodlist = findViewById(R.id.foodlist);
        customadapter = new CustomFoodAdapter(this, R.layout.collayout, foods_list);
        foodlist.setAdapter(customadapter);
        foodlist.setOnItemClickListener((parent, view, position, id) -> {
            Intent i = new Intent(MainActivity.this, foodinfo.class);
            i.putExtra("selectedFood", foods_list.get(position));
            startActivity(i);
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
            Intent intent = new Intent(MainActivity.this, CheckOut.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_add) {
            Intent intent = new Intent(MainActivity.this, AddProduct.class);
            startActivityForResult(intent, ADD_PRODUCT_REQUEST_CODE);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == ADD_PRODUCT_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            Food newFood = (Food) data.getSerializableExtra("newFood");
            if (newFood != null) {
                foods_list.add(newFood);
                customadapter.notifyDataSetChanged();
            }
        }
    }
}
