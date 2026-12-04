package com.example.assignment_1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.assignment_1.databinding.ActivityMainBinding;
import com.example.assignment_1.db.AppDatabase;
import com.example.assignment_1.db.Recipe;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements RecipeAdapter.OnRecipeClickListener {

    private ActivityMainBinding binding;
    private RecipeAdapter adapter;
    private List<Recipe> recipeList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupRecyclerView();

        binding.fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddNewRecipe.class);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        adapter = new RecipeAdapter(this, recipeList, this);
        binding.recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        binding.recyclerView.setAdapter(adapter);
    }

    private void loadRecipes() {
        recipeList = AppDatabase.getInstance(this).recipeDao().getAllRecipes();
        adapter.setRecipeList(recipeList);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecipes();
    }

    @Override
    public void onDeleteClick(Recipe recipe, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Recipe")
                .setMessage("Are you sure you want to delete \"" + recipe.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    AppDatabase.getInstance(MainActivity.this).recipeDao().delete(recipe);
                    Toast.makeText(MainActivity.this, "Recipe deleted successfully", Toast.LENGTH_SHORT).show();
                    loadRecipes();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEditClick(Recipe recipe, int position) {
        Intent intent = new Intent(MainActivity.this, EditCard.class);
        intent.putExtra("recipe", recipe);
        startActivity(intent);
    }

    @Override
    public void onItemClick(Recipe recipe, int position) {
        // Do nothing when clicking card body
    }
}