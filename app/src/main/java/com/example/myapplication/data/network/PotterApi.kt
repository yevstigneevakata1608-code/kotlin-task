package com.example.myapplication.data.network

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PotterApi {
    @GET("{lang}/books")
    suspend fun getBooks(
        @Path("lang") lang: String = "en",
        @Query("max") max: Int? = null,
        @Query("page") page: Int? = null,
        @Query("search") search: String? = null
    ): List<BookDto>

    @GET("{lang}/characters")
    suspend fun getCharacters(
        @Path("lang") lang: String = "en",
        @Query("max") max: Int? = null,
        @Query("page") page: Int? = null,
        @Query("search") search: String? = null
    ): List<CharacterDto>

    @GET("{lang}/houses")
    suspend fun getHouses(
        @Path("lang") lang: String = "en"
    ): List<HouseDto>

    @GET("{lang}/spells")
    suspend fun getSpells(
        @Path("lang") lang: String = "en",
        @Query("max") max: Int? = null,
        @Query("page") page: Int? = null,
        @Query("search") search: String? = null
    ): List<SpellDto>
}

@JsonClass(generateAdapter = true)
data class BookDto(
    val number: Int,
    val title: String,
    val originalTitle: String,
    val releaseDate: String,
    val description: String,
    val pages: Int,
    val cover: String
)

@JsonClass(generateAdapter = true)
data class CharacterDto(
    val fullName: String,
    val nickname: String,
    val hogwartsHouse: String,
    val interpretedBy: String,
    val children: List<String>,
    val image: String,
    val birthdate: String
)

@JsonClass(generateAdapter = true)
data class HouseDto(
    val house: String,
    val emoji: String,
    val founder: String,
    val colors: List<String>,
    val animal: String
)

@JsonClass(generateAdapter = true)
data class SpellDto(
    val spell: String,
    val use: String
)


