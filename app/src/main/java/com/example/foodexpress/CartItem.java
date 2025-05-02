package com.example.foodexpress;

import com.example.foodexpress.Food;

import java.io.Serializable;

public class CartItem implements Serializable {
    private Food food;
    private int quantity;

    // Constructor to initialize Food and Quantity
    public CartItem(Food food, int quantity) {
        this.food = food;
        this.quantity = quantity;
    }

    // Getter and Setter for Food
    public Food getFood() {
        return food;
    }

    public void setFood(Food food) {
        this.food = food;
    }

    // Getter and Setter for Quantity
    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Method to calculate the total price of this CartItem (food's price * quantity)
    public double getTotalPrice() {
        return food.getPrice() * quantity;
    }
    
}
