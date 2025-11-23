package com.example.myapplication.domain.model

data class Profile(
    val fullName: String = "",
    val avatarUri: String = "",
    val resumeUrl: String = "",
    val position: String = "",
    val favoritePairTime: String = "" // Format: HH:mm
)

