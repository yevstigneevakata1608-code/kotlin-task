package com.example.myapplication.model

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

data class WizardCharacter(
    val id: String,
    val fullName: String,
    val nickname: String,
    val hogwartsHouse: String,
    val interpretedBy: String,
    val children: List<String>,
    val image: String,
    val birthdate: String
)

data class House(
    val id: String,
    val house: String,
    val emoji: String,
    val founder: String,
    val colors: List<String>,
    val animal: String
)

data class Spell(
    val id: String,
    val spell: String,
    val use: String
)


