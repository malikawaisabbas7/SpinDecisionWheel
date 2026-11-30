package com.example.spindecisionwheel.model

import androidx.compose.ui.tooling.preview.Preview
import java.util.UUID
import kotlin.random.Random

data class Entry(val id: String, val label: String)
data class Wheel(val id: String, val name: String, val entries: List<Entry>)

fun newId(): String = UUID.randomUUID().toString()

val presets = listOf(
    preset("food", "What should we eat?", "Pizza", "Sushi", "Burger", "Asian", "Pasta", "Street food"),
    preset("movies", "Movie night", "Comedy", "Action", "Thriller", "Romance", "Animation", "Random classic"),
    preset("date-ideas", "Date night", "Cocktails", "Restaurant", "Sunset walk", "Home date", "Dessert run", "Surprise me"),
    preset("weekend-plans", "Weekend plan", "Beach", "Hike", "Brunch", "Road trip", "Stay home", "Try something…"),
    preset("group-picks", "Friends challenge", "Truth", "Dare", "Tell a story", "Choose the m…", "Buy snacks", "Pick the next pl…"),
    preset("who-does-it", "Who does it?", "You", "Me", "Together", "Rock-paper…"),
)

private fun preset(id: String, name: String, vararg labels: String) =
    Wheel(id, name, labels.mapIndexed { index, label -> Entry("$id-$index", label) })

fun parseOptions(text: String): List<String> = text.lineSequence()
    .map(String::trim).filter(String::isNotEmpty).toList()

fun pickIndex(count: Int, random: Random = Random.Default): Int = random.nextInt(count)

fun stopAngle(current: Float, index: Int, count: Int): Float {
    val center = (index + 0.5f) * (360f / count)
    val delta = ((-center - current) % 360f + 360f) % 360f
    return current + 1440f + delta
}

fun Wheel.withoutEntry(id: String): Wheel = copy(entries = entries.filterNot { it.id == id })
