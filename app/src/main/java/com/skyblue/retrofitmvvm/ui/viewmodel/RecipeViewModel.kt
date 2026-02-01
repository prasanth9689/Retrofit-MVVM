package com.skyblue.retrofitmvvm.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.skyblue.retrofitmvvm.model.Recipe
import com.skyblue.retrofitmvvm.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    private var currentPage = 0
    private val pageSize = 10
    private var isLastPage = false
    private var isLoadingMore = false
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCuisine = MutableStateFlow<String?>(null)
    private val _isSortedByRating = MutableStateFlow(false)
    private val _showFavoritesOnly = MutableStateFlow(false)

    val isSortedByRatingValue: Boolean
        get() = _isSortedByRating.value
    val selectedCuisineValue: String?
        get() = _selectedCuisine.value

    val allRecipes = combine(
        _searchQuery.debounce(300),
        _selectedCuisine,
        _isSortedByRating,
        _showFavoritesOnly
    ) { query, cuisine, sort, favOnly ->
        repository.getFilteredAndSortedRecipes("%$query%", cuisine, sort, favOnly)
    }.flatMapLatest { flow ->
        flow
    }.asLiveData()

    fun toggleSort(sort: Boolean) { _isSortedByRating.value = sort }
    fun setCuisine(cuisine: String?) { _selectedCuisine.value = cuisine }

    fun onSearchQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery
    }

    init {
        refreshRecipes()
    }

    private fun refreshRecipes() {
        viewModelScope.launch {
            val count = repository.getRecipeCount()
            if (count == 0) {
                _isLoading.value = true
                repository.fetchAndSaveRecipes(30, 0)
                _isLoading.value = false
            }
        }
    }

    fun loadRecipes() {
        if (isLoadingMore || isLastPage) return

        viewModelScope.launch {
            _isLoading.value = true
            isLoadingMore = true

            repository.fetchRecipesFromApi(pageSize, currentPage * pageSize).fold(
                onSuccess = { recipes ->
                    currentPage++
                    val count = repository.getRecipeCount()
                    isLastPage = count >= 50
                    _error.value = null
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Unknown error occurred"
                }
            )

            _isLoading.value = false
            isLoadingMore = false
        }
    }

    val showFavoritesOnlyValue: Boolean
        get() = _showFavoritesOnly.value

    fun toggleFavoritesFilter(showOnly: Boolean) {
        _showFavoritesOnly.value = showOnly
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateFavoriteStatus(recipe.id, !recipe.isFavorite)
        }
    }

    suspend fun getRecipeById(id: Int): Recipe? {
        return repository.getRecipeById(id)
    }
}