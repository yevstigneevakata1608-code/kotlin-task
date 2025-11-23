package com.example.myapplication.data

import com.example.myapplication.data.network.BookDto
import com.example.myapplication.data.network.CharacterDto
import com.example.myapplication.data.network.HouseDto
import com.example.myapplication.data.network.PotterApi
import com.example.myapplication.data.network.SpellDto
import com.example.myapplication.domain.model.Book
import com.example.myapplication.domain.model.Character
import com.example.myapplication.domain.model.House
import com.example.myapplication.domain.model.Spell
import com.example.myapplication.domain.repository.PotterRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class NetworkPotterRepository(
    private val api: PotterApi = defaultApi()
) : PotterRepository {

    override suspend fun getBooks(): List<Book> = api.getBooks().mapIndexed { index, b -> b.toDomain(index) }
    override suspend fun getBook(id: String): Book? = getBooks().find { it.id == id }
    override suspend fun getCharacters(): List<Character> = api.getCharacters().mapIndexed { index, c -> c.toDomain(index) }
    override suspend fun getCharacter(id: String): Character? = getCharacters().find { it.id == id }
    override suspend fun getHouses(): List<House> = api.getHouses().mapIndexed { index, h -> h.toDomain(index) }
    override suspend fun getHouse(id: String): House? = getHouses().find { it.id == id }
    override suspend fun getSpells(): List<Spell> = api.getSpells().mapIndexed { index, s -> s.toDomain(index) }
    override suspend fun getSpell(id: String): Spell? = getSpells().find { it.id == id }

    private fun BookDto.toDomain(index: Int) = Book(
        id = (index + 1).toString(),
        number = number,
        title = title,
        originalTitle = originalTitle,
        releaseDate = releaseDate,
        description = description,
        pages = pages,
        cover = cover
    )

    private fun CharacterDto.toDomain(index: Int) = Character(
        id = (index + 1).toString(),
        fullName = fullName,
        nickname = nickname,
        hogwartsHouse = hogwartsHouse,
        interpretedBy = interpretedBy,
        children = children,
        image = image,
        birthdate = birthdate
    )

    private fun HouseDto.toDomain(index: Int) = House(
        id = (index + 1).toString(),
        house = house,
        emoji = emoji,
        founder = founder,
        colors = colors,
        animal = animal
    )

    private fun SpellDto.toDomain(index: Int) = Spell(
        id = (index + 1).toString(),
        spell = spell,
        use = use
    )

    companion object {
        private fun defaultApi(): PotterApi {
            val logger = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
            val client = OkHttpClient.Builder().addInterceptor(logger).build()
            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()
            val retrofit = Retrofit.Builder()
                .baseUrl("https://potterapi-fedeperin.vercel.app/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
            return retrofit.create(PotterApi::class.java)
        }
    }
}


