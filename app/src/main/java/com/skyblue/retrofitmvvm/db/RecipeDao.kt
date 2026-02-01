package com.skyblue.retrofitmvvm.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.skyblue.retrofitmvvm.model.Recipe
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes ORDER BY id ASC")
    fun getAllRecipes(): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE isCompleted = 1 ORDER BY completedAt DESC")
    fun getCompletedRecipes(): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE isCompleted = 0 ORDER BY id ASC")
    fun getIncompleteRecipes(): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getRecipeById(id: Int): Recipe?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<Recipe>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: Recipe)

    @Update
    suspend fun updateRecipe(recipe: Recipe)

    @Query("UPDATE recipes SET isCompleted = :isCompleted, completedAt = :completedAt WHERE id = :id")
    suspend fun updateRecipeCompletion(id: Int, isCompleted: Boolean, completedAt: Long?)

    @Delete
    suspend fun deleteRecipe(recipe: Recipe)

    @Query("DELETE FROM recipes")
    suspend fun deleteAllRecipes()

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun getRecipeCount(): Int

    @Query("SELECT * FROM recipes WHERE name LIKE :query")
    fun searchRecipes(query: String): Flow<List<Recipe>>

    @Query("""
    SELECT * FROM recipes 
    WHERE (:cuisine IS NULL OR cuisine = :cuisine) 
    AND (name LIKE :query)
    ORDER BY 
    CASE WHEN :sortByRating = 1 THEN rating END DESC,
    CASE WHEN :sortByRating = 0 THEN id END ASC
""")
    fun getFilteredAndSortedRecipes(
        query: String,
        cuisine: String?,
        sortByRating: Boolean
    ): Flow<List<Recipe>>

    @Query("UPDATE recipes SET isFavorite = :isFav WHERE id = :recipeId")
    suspend fun updateFavoriteStatus(recipeId: Int, isFav: Boolean)

    @Query("SELECT * FROM recipes WHERE isFavorite = 1")
    fun getFavoriteRecipes(): Flow<List<Recipe>>

    @Query("""
    SELECT * FROM recipes 
    WHERE (:cuisine IS NULL OR cuisine = :cuisine) 
    AND (name LIKE :query)
    AND (:favOnly = 0 OR isFavorite = 1)
    ORDER BY 
    CASE WHEN :sortByRating = 1 THEN rating END DESC,
    CASE WHEN :sortByRating = 0 THEN id END ASC
""")
    fun getFilteredAndSortedRecipes(
        query: String,
        cuisine: String?,
        sortByRating: Int,
        favOnly: Int // 1 for true, 0 for false
    ): Flow<List<Recipe>>

}