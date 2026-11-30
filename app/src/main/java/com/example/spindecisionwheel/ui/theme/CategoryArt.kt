package com.example.spindecisionwheel.ui.theme

import androidx.annotation.DrawableRes
import com.example.spindecisionwheel.R

@DrawableRes
internal fun categoryArt(wheelId: String): Int = when (wheelId) {
    "food" -> R.drawable.art_food
    "movies" -> R.drawable.art_movie
    "date-ideas" -> R.drawable.art_date
    "weekend-plans" -> R.drawable.art_weekend
    "group-picks" -> R.drawable.art_group
    "who-does-it" -> R.drawable.art_chore
    else -> R.drawable.art_editor_stars
}
