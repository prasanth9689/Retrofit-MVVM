package com.skyblue.retrofitmvvm.repository

import com.skyblue.retrofitmvvm.api.RecipeApiService
import com.skyblue.retrofitmvvm.db.RecipeDao
import com.skyblue.retrofitmvvm.model.Recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RecipeRepository {

    private val apiService: RecipeApiService
    private val recipeDao: RecipeDao

    @Inject
    constructor(apiService: RecipeApiService, recipeDao: RecipeDao) {
        this.apiService = apiService
        this.recipeDao = recipeDao
    }

    suspend fun fetchAndSaveRecipes(limit: Int, skip: Int): Result<Unit> {
        return try {
            val response = apiService.getRecipes(limit, skip)
            if (response.isSuccessful && response.body() != null) {
                val apiRecipes = response.body()!!.recipes
                recipeDao.insertRecipes(apiRecipes)
                Result.success(Unit)
            } else {
                Result.failure(Exception("API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchRecipesFromApi(limit: Int, skip: Int): Result<List<Recipe>> {
        return try {
            val response = apiService.getRecipes(limit, skip)
            if (response.isSuccessful && response.body() != null) {
                val recipes = response.body()!!.recipes
                recipeDao.insertRecipes(recipes)
                Result.success(recipes)
            } else {
                Result.failure(Exception("Failed to load recipes"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRecipeCount(): Int = withContext(Dispatchers.IO) {
        recipeDao.getRecipeCount()
    }

    suspend fun deleteRecipe(recipe: Recipe) {
        recipeDao.deleteRecipe(recipe)
    }

    fun getFilteredAndSortedRecipes(
        query: String,
        cuisine: String?,
        sortByRating: Boolean,
        favOnly: Boolean
    ): Flow<List<Recipe>> {
        val sortInt = if (sortByRating) 1 else 0
        val favInt = if (favOnly) 1 else 0
        return recipeDao.getFilteredAndSortedRecipes(query, cuisine, sortInt, favInt)
    }

    suspend fun updateFavoriteStatus(recipeId: Int, isFav: Boolean) {
        recipeDao.updateFavoriteStatus(recipeId, isFav)
    }

    suspend fun getRecipeById(id: Int): Recipe? = recipeDao.getRecipeById(id)
}

