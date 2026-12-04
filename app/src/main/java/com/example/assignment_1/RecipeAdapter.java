package com.example.assignment_1;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.assignment_1.databinding.ActivityItemCardBinding;
import com.example.assignment_1.db.Recipe;

import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    public interface OnRecipeClickListener {
        void onDeleteClick(Recipe recipe, int position);
        void onEditClick(Recipe recipe, int position);
        void onItemClick(Recipe recipe, int position);
    }

    private final Context context;
    private List<Recipe> recipeList;
    private final OnRecipeClickListener listener;

    public RecipeAdapter(Context context, List<Recipe> recipeList, OnRecipeClickListener listener) {
        this.context = context;
        this.recipeList = recipeList;
        this.listener = listener;
    }

    public void setRecipeList(List<Recipe> recipeList) {
        this.recipeList = recipeList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ActivityItemCardBinding binding = ActivityItemCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RecipeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);
        holder.bind(recipe, listener, position);
    }

    @Override
    public int getItemCount() {
        return recipeList != null ? recipeList.size() : 0;
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        private final ActivityItemCardBinding binding;

        public RecipeViewHolder(@NonNull ActivityItemCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Recipe recipe, OnRecipeClickListener listener, int position) {
            binding.tvItemName.setText(recipe.getName());
            binding.tvItemPrice.setText(recipe.getPrice());
            binding.tvItemDescription.setText(recipe.getDescription());

            String prepTime = recipe.getPrepTime() != null ? recipe.getPrepTime().trim() : "";
            if (!prepTime.isEmpty()) {
                if (!prepTime.endsWith("m") && !prepTime.endsWith("min") && !prepTime.endsWith("mins")) {
                    binding.tvItemDistance.setText(prepTime + " m");
                } else {
                    binding.tvItemDistance.setText(prepTime);
                }
            } else {
                binding.tvItemDistance.setText("");
            }

            if (recipe.getImageUri() != null && !recipe.getImageUri().isEmpty()) {
                try {
                    binding.ivItemImage.setImageURI(Uri.parse(recipe.getImageUri()));
                } catch (Exception e) {
                    binding.ivItemImage.setImageResource(R.drawable.ic_launcher_background);
                }
            } else {
                binding.ivItemImage.setImageResource(R.drawable.ic_launcher_background);
            }

            binding.btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(recipe, position);
                }
            });

            binding.btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(recipe, position);
                }
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(recipe, position);
                }
            });
        }
    }
}