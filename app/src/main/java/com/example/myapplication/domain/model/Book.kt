package com.example.myapplication.domain.model

data class Book(
    val id: String,
    val number: Int,
    val title: String,
    val originalTitle: String,
    val releaseDate: String,
    val description: String,
    val pages: Int,
    val cover: String
)
