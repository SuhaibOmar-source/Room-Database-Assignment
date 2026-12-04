package com.example.assignment_1;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.assignment_1.databinding.ActivityAddNewRecipeBinding;
import com.example.assignment_1.db.AppDatabase;
import com.example.assignment_1.db.Recipe;

public class AddNewRecipe extends AppCompatActivity {

    private ActivityAddNewRecipeBinding binding;
    private String selectedImageUriStr = "";
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAddNewRecipeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            try {
                                getContentResolver().takePersistableUriPermission(
                                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            selectedImageUriStr = uri.toString();
                            binding.ivMealImage.setImageURI(uri);
                        }
                    }
                }
        );

        binding.btnSelectImage.setOnClickListener(v -> openImagePicker());
        binding.btnSave.setOnClickListener(v -> saveRecipe());
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        imagePickerLauncher.launch(intent);
    }

    private void saveRecipe() {
        String name = binding.etMealName.getText() != null ? binding.etMealName.getText().toString().trim() : "";
        String price = binding.etPrice.getText() != null ? binding.etPrice.getText().toString().trim() : "";
        String description = binding.etDescription.getText() != null ? binding.etDescription.getText().toString().trim() : "";
        String prepTime = binding.etPrepTime.getText() != null ? binding.etPrepTime.getText().toString().trim() : "";

        if (selectedImageUriStr.isEmpty()) {
            Toast.makeText(this, "Please select a meal image", Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.isEmpty() || price.isEmpty() || description.isEmpty() || prepTime.isEmpty()) {
            Toast.makeText(this, "All fields are required. Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Recipe recipe = new Recipe(name, price, description, prepTime, selectedImageUriStr);
        AppDatabase.getInstance(this).recipeDao().insert(recipe);

        Toast.makeText(this, "Recipe Saved Successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}