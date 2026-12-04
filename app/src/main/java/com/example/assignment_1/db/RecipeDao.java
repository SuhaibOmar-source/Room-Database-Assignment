package com.example.assignment_1.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface RecipeDao {

    @Insert
    long insert(Recipe recipe);

    @Update
    void update(Recipe recipe);

    @Delete
    void delete(Recipe recipe);

    @Query("SELECT * FROM recipes ORDER BY id DESC")
    List<Recipe> getAllRecipes();

    @Query("DELETE FROM recipes WHERE id = :id")
    void deleteById(int id);
}