package com.skyblue.retrofitmvvm.ui

import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.skyblue.retrofitmvvm.databinding.ActivityRecipeDetailBinding
import com.skyblue.retrofitmvvm.model.Recipe
import com.skyblue.retrofitmvvm.ui.viewmodel.RecipeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RecipeDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipeDetailBinding
    private val viewModel: RecipeViewModel by viewModels()
    private var currentRecipe: Recipe? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupBackNavigation()

        val recipeId = intent.getIntExtra("recipe_id", -1)
        val transitionName = intent.getStringExtra("transition_name")

        binding.ivFavorite.setOnClickListener { handleFavoriteClick(it) }

        binding.ivDetailImage.transitionName = transitionName

        lifecycleScope.launch {
            val recipe = viewModel.getRecipeById(recipeId)
            if (recipe != null) {
                currentRecipe = recipe
                updateFavoriteIcon(recipe.isFavorite)
                displayRecipeDetails(recipe)
            } else {
                supportStartPostponedEnterTransition()
                finish()
            }
        }
    }

    private fun handleFavoriteClick(view: View) {
        val recipe = currentRecipe ?: return
        val updatedRecipe = recipe.copy(isFavorite = true)
        currentRecipe = updatedRecipe
        updateFavoriteIcon(updatedRecipe.isFavorite)
        viewModel.toggleFavorite(recipe)
        view.animate().scaleX(1.2f).scaleY(1.2f).setDuration(100).withEndAction {
            view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
        }.start()
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                supportFinishAfterTransition()
            }
        })
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""
        supportPostponeEnterTransition()
    }

    private fun updateFavoriteIcon(isFavorite: Boolean) {
       // val icon = if (isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
       // binding.ivFavorite.setImageResource(icon)
    }

    private fun displayRecipeDetails(recipe: Recipe) {
        binding.tvDetailTitle.text = recipe.name

        val bulletedIngredients = recipe.ingredients.joinToString("\n") { "• $it" }
        binding.tvIngredients.text = formatHeader("Ingredients", bulletedIngredients)

        val numberedInstructions = recipe.instructions.mapIndexed { index, step ->
            "${index + 1}. $step"
        }.joinToString("\n\n")

        binding.tvInstructions.text = formatHeader("Instructions", numberedInstructions)

        Glide.with(this)
            .load(recipe.image)
            .into(object : CustomTarget<Drawable>() {
                override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
                    binding.ivDetailImage.setImageDrawable(resource)
                    supportStartPostponedEnterTransition()
                }

                override fun onLoadCleared(placeholder: Drawable?) {}

                override fun onLoadFailed(errorDrawable: Drawable?) {
                    supportStartPostponedEnterTransition()
                }
            })
    }

    private fun formatHeader(header: String, body: String): SpannableStringBuilder {
        val builder = SpannableStringBuilder()

        builder.append(header + "\n\n")
        builder.setSpan(
            StyleSpan(Typeface.BOLD),
            0, header.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        builder.append(body)
        return builder
    }

    override fun onSupportNavigateUp(): Boolean {
        supportFinishAfterTransition()
        return true
    }
}