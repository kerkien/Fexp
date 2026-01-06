package com.example.foodexpress;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;
import java.util.List;

public class CheckOut extends AppCompatActivity {

    private FusedLocationProviderClient fusedLocationClient;

    private static final int SMS_PERMISSION_REQUEST_CODE = 100;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 200;

    private Button locationButton;
    private RecyclerView recyclerView;
    private CartAdapter cartAdapter;
    private TextView totalPriceTextView;
    private final List<CartItem> cartItems = new ArrayList<>();
    private String orderMessage = "";

    private GeoPoint selectedLocation = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().load(getApplicationContext(), androidx.preference.PreferenceManager.getDefaultSharedPreferences(getApplicationContext()));
        setContentView(R.layout.activity_check_out);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        recyclerView = findViewById(R.id.cartRecyclerView);
        locationButton = findViewById(R.id.locationButton);
        totalPriceTextView = findViewById(R.id.totalPrice);

        cartItems.addAll(CartManager.getCartItems());

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL)); // Add dividers
        cartAdapter = new CartAdapter(this, cartItems);
        recyclerView.setAdapter(cartAdapter);

        updateTotalPrice(); // Update total price initially

        findViewById(R.id.clearCartButton).setOnClickListener(v -> clearCart());
        findViewById(R.id.purchaseButton).setOnClickListener(v -> makePurchase());
        locationButton.setOnClickListener(v -> requestLocationPermissionAndShowMap());
    }

    private void requestLocationPermissionAndShowMap() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            showLocationBottomSheet();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void showLocationBottomSheet() {
        MapBottomSheetDialog mapBottomSheetDialog = new MapBottomSheetDialog(this, point -> {
            selectedLocation = point;
            orderMessage = "Order Location - Latitude: " + point.getLatitude() + ", Longitude: " + point.getLongitude();
            Toast.makeText(CheckOut.this, "Location selected: " + point.getLatitude() + ", " + point.getLongitude(), Toast.LENGTH_SHORT).show();
        });
        mapBottomSheetDialog.show();
    }

    private void clearCart() {
        cartItems.clear();
        CartManager.clearCart();
        cartAdapter.notifyDataSetChanged();
        updateTotalPrice();
    }

    private void makePurchase() {
        if (selectedLocation == null) {
            Toast.makeText(this, "Please select a delivery location first.", Toast.LENGTH_SHORT).show();
            return;
        }

        showPhoneNumberDialog(); // Show dialog to enter phone number
    }

    private void showPhoneNumberDialog() {
        // Create a dialog to enter phone number
        AlertDialog.Builder builder = new AlertDialog.Builder(CheckOut.this);
        builder.setTitle("Enter your phone number");

        // Create an EditText field for the phone number input
        final EditText phoneNumberEditText = new EditText(CheckOut.this);
        phoneNumberEditText.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        builder.setView(phoneNumberEditText);

        // Set positive button action (send SMS)
        builder.setPositiveButton("Send SMS", (dialog, which) -> {
            String phoneNumber = phoneNumberEditText.getText().toString().trim();
            if (phoneNumber.isEmpty()) {
                Toast.makeText(CheckOut.this, "Please enter a valid phone number.", Toast.LENGTH_SHORT).show();
            } else {
                if (ContextCompat.checkSelfPermission(CheckOut.this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(CheckOut.this, new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_REQUEST_CODE);
                } else {
                    String message = buildOrderMessage();
                    sendSMS(phoneNumber, message);
                }
            }
        });

        // Set negative button action (cancel)
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        // Show the dialog
        builder.show();
    }

    private void sendSMS(String phoneNumber, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage("+21622244149", null, message, null, null);
            Toast.makeText(this, "SMS sent successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "SMS failed to send. Please try again.", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private String buildOrderMessage() {
        StringBuilder sb = new StringBuilder();
        sb.append("Your purchase is successful!\n");
        for (CartItem item : cartItems) {
            sb.append(item.getFood().getName())
                    .append(" x")
                    .append(item.getQuantity())
                    .append(" ($")
                    .append(String.format("%.2f", item.getTotalPrice()))
                    .append(")\n");
        }
        sb.append("Total: $").append(String.format("%.2f", CartManager.getTotalPrice())).append("\n");
        sb.append(orderMessage);
        return sb.toString();
    }

    private void updateTotalPrice() {
        double totalPrice = CartManager.getTotalPrice();
        totalPriceTextView.setText(String.format("$%.2f", totalPrice));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                String message = buildOrderMessage();
                sendSMS("+21622244149", message);
            } else {
                Toast.makeText(this, "Permission denied to send SMS.", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showLocationBottomSheet();
            } else {
                Toast.makeText(this, "Permission denied to access location.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
