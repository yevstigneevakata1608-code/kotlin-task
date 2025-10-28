package com.example.myapplication.data.repository

import com.example.myapplication.data.local.db.FavoriteBook
import com.example.myapplication.di.AppDI
import kotlinx.coroutines.flow.Flow

class FavoritesRepository {
    private val dao = AppDI.db.favoriteBookDao()

    fun observeFavorites(): Flow<List<FavoriteBook>> = dao.observeAll()

    suspend fun addFavorite(id: String, title: String, cover: String) {
        dao.insert(FavoriteBook(id = id, title = title, cover = cover))
    }

    suspend fun removeFavorite(id: String) {
        dao.deleteById(id)
    }
}


