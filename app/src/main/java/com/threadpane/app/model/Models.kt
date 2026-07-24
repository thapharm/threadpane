package com.threadpane.app.model

import androidx.compose.ui.graphics.Color

enum class FeedDestination(val label: String) {
    Home("Home"),
    Popular("Popular"),
    Saved("Saved"),
}

data class Post(
    val id: String,
    val community: String,
    val author: String,
    val age: String,
    val title: String,
    val body: String,
    val mediaLabel: String?,
    val mediaColors: List<Color>,
    val score: Int,
    val commentCount: Int,
    val isVoted: Boolean = false,
    val isSaved: Boolean = false,
)

data class Comment(
    val id: String,
    val author: String,
    val age: String,
    val body: String,
    val score: Int,
    val depth: Int,
    val accent: Color,
)
