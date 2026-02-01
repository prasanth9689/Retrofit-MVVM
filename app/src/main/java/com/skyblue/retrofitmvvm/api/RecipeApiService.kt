package com.skyblue.retrofitmvvm.api

import com.skyblue.retrofitmvvm.model.RecipeResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface RecipeApiService {
    @GET("recipes")
    suspend fun getRecipes(
        @Query("limit") limit: Int = 10,
        @Query("skip") skip: Int = 0
    ): Response<RecipeResponse>
}