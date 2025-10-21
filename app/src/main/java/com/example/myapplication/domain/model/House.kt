package com.example.myapplication.domain.model

data class House(
    val id: String,
    val house: String,
    val emoji: String,
    val founder: String,
    val colors: List<String>,
    val animal: String
)
