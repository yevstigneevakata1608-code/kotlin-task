package com.example.myapplication.domain.model

data class Character(
    val id: String,
    val fullName: String,
    val nickname: String,
    val hogwartsHouse: String,
    val interpretedBy: String,
    val children: List<String>,
    val image: String,
    val birthdate: String
)
