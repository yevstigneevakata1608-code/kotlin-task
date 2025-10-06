package com.example.myapplication.data

import com.example.myapplication.model.Book
import com.example.myapplication.model.House
import com.example.myapplication.model.Spell
import com.example.myapplication.model.WizardCharacter

interface PotterRepository {
    fun getBooks(): List<Book>
    fun getBook(id: String): Book?
    fun getCharacters(): List<WizardCharacter>
    fun getCharacter(id: String): WizardCharacter?
    fun getHouses(): List<House>
    fun getHouse(id: String): House?
    fun getSpells(): List<Spell>
    fun getSpell(id: String): Spell?
}

class FakePotterRepository : PotterRepository {
    private val books = listOf(
        Book(
            id = "1",
            number = 1,
            title = "Философский камень",
            originalTitle = "Philosopher's Stone",
            releaseDate = "1997-06-26",
            description = "Первое приключение Гарри Поттера.",
            pages = 223,
            cover = "https://images-na.ssl-images-amazon.com/images/I/81YOuOGFCJL.jpg"
        ),
        Book(
            id = "2",
            number = 2,
            title = "Тайная комната",
            originalTitle = "Chamber of Secrets",
            releaseDate = "1998-07-02",
            description = "В Хогвартсе открыта Тайная комната.",
            pages = 251,
            cover = "https://images-na.ssl-images-amazon.com/images/I/91HHqVTAJQL.jpg"
        )
    )

    private val characters = listOf(
        WizardCharacter(
            id = "hp",
            fullName = "Harry Potter",
            nickname = "The Boy Who Lived",
            hogwartsHouse = "Gryffindor",
            interpretedBy = "Daniel Radcliffe",
            children = listOf("James", "Albus", "Lily"),
            image = "https://raw.githubusercontent.com/fedeperin/potterapi-assets/main/characters/harry.jpg",
            birthdate = "July 31, 1980"
        ),
        WizardCharacter(
            id = "hg",
            fullName = "Hermione Granger",
            nickname = "Hermione",
            hogwartsHouse = "Gryffindor",
            interpretedBy = "Emma Watson",
            children = listOf("Rose", "Hugo"),
            image = "https://raw.githubusercontent.com/fedeperin/potterapi-assets/main/characters/hermione.jpg",
            birthdate = "September 19, 1979"
        )
    )

    private val houses = listOf(
        House(
            id = "gryffindor",
            house = "Gryffindor",
            emoji = "🦁",
            founder = "Godric Gryffindor",
            colors = listOf("red", "gold"),
            animal = "lion"
        ),
        House(
            id = "slytherin",
            house = "Slytherin",
            emoji = "🐍",
            founder = "Salazar Slytherin",
            colors = listOf("green", "silver"),
            animal = "snake"
        )
    )

    private val spells = listOf(
        Spell(id = "expelliarmus", spell = "Expelliarmus", use = "Disarming Charm"),
        Spell(id = "lumos", spell = "Lumos", use = "Creates light at wand tip")
    )

    override fun getBooks(): List<Book> = books
    override fun getBook(id: String): Book? = books.find { it.id == id }
    override fun getCharacters(): List<WizardCharacter> = characters
    override fun getCharacter(id: String): WizardCharacter? = characters.find { it.id == id }
    override fun getHouses(): List<House> = houses
    override fun getHouse(id: String): House? = houses.find { it.id == id }
    override fun getSpells(): List<Spell> = spells
    override fun getSpell(id: String): Spell? = spells.find { it.id == id }
}


