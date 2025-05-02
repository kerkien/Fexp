package com.example.foodexpress;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class AddProduct extends AppCompatActivity {

    private static final int CAMERA_REQUEST_CODE = 1;

    private EditText foodNameEditText, priceEditText, descriptionEditText;
    private ImageView foodImageView;
    private Button takePictureButton, saveButton;

    private Bitmap takenPhotoBitmap; // 📸 Store the photo taken

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        foodNameEditText = findViewById(R.id.foodNameEditText);
        priceEditText = findViewById(R.id.priceEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        foodImageView = findViewById(R.id.foodImageView);
        takePictureButton = findViewById(R.id.takePictureButton);
        saveButton = findViewById(R.id.saveButton);

        takePictureButton.setOnClickListener(v -> openCamera());
        saveButton.setOnClickListener(v -> saveFood()); // ✅ Save on button click
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(cameraIntent, CAMERA_REQUEST_CODE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            takenPhotoBitmap = (Bitmap) data.getExtras().get("data");
            foodImageView.setImageBitmap(takenPhotoBitmap);

            // Save the photo to a file (this could be handled better with FileProvider for access)
            File photoFile = new File(getExternalFilesDir(null), "food_photo.jpg");
            try (FileOutputStream out = new FileOutputStream(photoFile)) {
                takenPhotoBitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error saving photo", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveFood() {
}}
