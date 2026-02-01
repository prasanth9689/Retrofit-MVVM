package com.skyblue.retrofitmvvm.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.skyblue.retrofitmvvm.model.Recipe
import com.skyblue.retrofitmvvm.utils.Converters

@Database(
    entities = [
        Recipe::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun recipeDao(): RecipeDao
}