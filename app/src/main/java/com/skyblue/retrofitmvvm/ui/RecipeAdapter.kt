package com.skyblue.retrofitmvvm.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.skyblue.retrofitmvvm.databinding.ItemRecipeBinding
import com.skyblue.retrofitmvvm.model.Recipe
import com.skyblue.retrofitmvvm.R


class RecipeAdapter(
    private val onItemClick: (Recipe, ImageView) -> Unit,
    private val onFavoriteClick: (Recipe) -> Unit
) : ListAdapter<Recipe, RecipeAdapter.RecipeViewHolder>(RecipeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        return RecipeViewHolder(
            ItemRecipeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RecipeViewHolder(private val binding: ItemRecipeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(recipe: Recipe) {
            binding.apply {
                tvRecipeName.text = recipe.name

                binding.ivFavorite.setOnClickListener {
                    it.animate().scaleX(1.2f).scaleY(1.2f).setDuration(100).withEndAction {
                        it.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
                    }.start()

                    onFavoriteClick(recipe)
                }

                tvCuisine.text = recipe.cuisine
                tvDifficulty.text = recipe.difficulty
                tvRating.text = "★ ${recipe.rating}"
                tvPrepTime.text = "${recipe.prepTimeMinutes + recipe.cookTimeMinutes} min"

                binding.tvRating.text = "★ ${recipe.rating} (${recipe.reviewCount})"

                Glide.with(itemView.context)
                    .load(recipe.image)
                    .override(300, 300)
                    .placeholder(R.drawable.ic_launcher_background)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(ivRecipeImage)

                binding.ivRecipeImage.transitionName = "image_${recipe.id}"

                binding.root.setOnClickListener {
                    onItemClick(recipe, binding.ivRecipeImage)
                }
            }
        }
    }

    class RecipeDiffCallback : DiffUtil.ItemCallback<Recipe>() {
        override fun areItemsTheSame(oldItem: Recipe, newItem: Recipe): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Recipe, newItem: Recipe): Boolean = oldItem == newItem
    }
}

