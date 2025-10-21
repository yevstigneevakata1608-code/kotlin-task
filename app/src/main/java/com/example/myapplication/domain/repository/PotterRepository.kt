package com.example.myapplication.domain.repository

import com.example.myapplication.domain.model.Book
import com.example.myapplication.domain.model.Character
import com.example.myapplication.domain.model.House
import com.example.myapplication.domain.model.Spell

interface PotterRepository {
    suspend fun getBooks(): List<Book>
    suspend fun getBook(id: String): Book?
    suspend fun getCharacters(): List<Character>
    suspend fun getCharacter(id: String): Character?
    suspend fun getHouses(): List<House>
    suspend fun getHouse(id: String): House?
    suspend fun getSpells(): List<Spell>
    suspend fun getSpell(id: String): Spell?
}
