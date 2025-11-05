package com.example.memoriagua

data class MemoryCard(
    val text: String,
    val imageRes: Int,
    var isMatched: Boolean = false,
    var isFaceUp: Boolean = false
)