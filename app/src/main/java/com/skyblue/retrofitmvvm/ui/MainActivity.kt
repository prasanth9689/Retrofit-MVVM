package com.skyblue.retrofitmvvm.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.core.app.SharedElementCallback
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.switchmaterial.SwitchMaterial
import com.skyblue.retrofitmvvm.R
import com.skyblue.retrofitmvvm.databinding.ActivityMainBinding
import com.skyblue.retrofitmvvm.ui.viewmodel.RecipeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: RecipeViewModel by viewModels()
    private lateinit var adapter: RecipeAdapter
    private var needsRefresh = false

    private val detailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        needsRefresh = true
        adapter.submitList(viewModel.allRecipes.value)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupObservers()
        //setupInfiniteScroll()
    }

    private fun setupRecyclerView() {
        adapter = RecipeAdapter(
            onItemClick = { recipe, sharedImageView ->
                val intent = Intent(this, RecipeDetailActivity::class.java).apply {
                    putExtra("recipe_id", recipe.id)
                    putExtra("transition_name", sharedImageView.transitionName)
                }

                val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                    this,
                    sharedImageView,
                    sharedImageView.transitionName
                )

                detailLauncher.launch(intent, options)
            } ,

            onFavoriteClick = { recipe ->
                viewModel.toggleFavorite(recipe)
            }
        )
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }

        setExitSharedElementCallback(object : SharedElementCallback() {
            override fun onMapSharedElements(names: MutableList<String>?, sharedElements: MutableMap<String, View>?) {
            }
        })
    }

    private fun setupObservers() {
        viewModel.allRecipes.observe(this) { recipes ->

            if (recipes.isNullOrEmpty()) {
                adapter.submitList(null)

            } else {
                adapter.submitList(recipes)

                if (viewModel.isLoading.value != true) {
                    binding.recyclerView.visibility = View.VISIBLE
                    hideShimmer()
                }
            }

            val isViewingFavorites = viewModel.showFavoritesOnlyValue

            if (recipes.isEmpty() && isViewingFavorites) {
                binding.layoutEmptyState.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
            } else {
                binding.layoutEmptyState.visibility = View.GONE
                binding.recyclerView.visibility = View.VISIBLE
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                if (adapter.currentList.isEmpty()) {
                    showShimmer()
                    binding.layoutEmptyState.visibility = View.GONE
                } else {
                    binding.progressBar.visibility = View.VISIBLE
                }
            } else {
                binding.progressBar.visibility = View.GONE

                if (adapter.currentList.isNotEmpty()) {
                    hideShimmer()
                }
            }
        }
    }

    private fun showShimmer() {
        binding.shimmerLayout.startShimmer()
        binding.shimmerLayout.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE
    }

    private fun hideShimmer() {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.visibility = View.GONE
        binding.recyclerView.visibility = View.VISIBLE
    }

}