package com.example.vocab

// This data class represents a single spelling suggestion from the API
data class SpellCheckResponse(
    val word: String,
    val score: Int
)