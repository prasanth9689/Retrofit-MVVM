package com.skyblue.retrofitmvvm.di

import com.skyblue.retrofitmvvm.api.RecipeApiService
import com.skyblue.retrofitmvvm.db.RecipeDao
import com.skyblue.retrofitmvvm.repository.RecipeRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideRecipeRepository(
        apiService: RecipeApiService,
        recipeDao: RecipeDao
    ): RecipeRepository {
        return RecipeRepository(apiService, recipeDao)
    }
}