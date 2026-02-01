package com.skyblue.retrofitmvvm.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.skyblue.retrofitmvvm.utils.Converters
import kotlinx.parcelize.Parcelize

@Parcelize
data class RecipeResponse(
    val recipes: List<Recipe>,
    val total: Int,
    val skip: Int,
    val limit: Int
) : Parcelable

@Entity(tableName = "recipes")
@TypeConverters(Converters::class)
@Parcelize
data class Recipe(
    @PrimaryKey
    val id: Int,
    val name: String,
    val ingredients: List<String>,
    val instructions: List<String>,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val difficulty: String,
    val cuisine: String,
    val caloriesPerServing: Int,
    val tags: List<String>,
    val userId: Int,
    val image: String,
    val rating: Double,
    val reviewCount: Int,
    val mealType: List<String>,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    var isFavorite: Boolean = false
) : Parcelable {
    val formattedIngredients: String by lazy {
        "Ingredients:\n• " + ingredients.joinToString("\n• ")
    }

    val formattedInstructions: String by lazy {
        "Instructions:\n" + instructions.mapIndexed { index, instruction ->
            "${index + 1}. $instruction"
        }.joinToString("\n")
    }
}