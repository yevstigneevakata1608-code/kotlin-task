package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.FavoritesRepository
import com.example.myapplication.data.local.db.FavoriteBook
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repo: FavoritesRepository = FavoritesRepository()
) : ViewModel() {
    val favorites: StateFlow<List<FavoriteBook>> = repo.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun remove(id: String) {
        viewModelScope.launch { repo.removeFavorite(id) }
    }
}


