package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.FakePotterRepository
import com.example.myapplication.data.NetworkPotterRepository
import com.example.myapplication.data.PotterRepository
import com.example.myapplication.model.Book
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class BooksState(
    val books: List<Book> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class BooksViewModel(
    private val repository: PotterRepository = NetworkPotterRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(BooksState(loading = true))
    val uiState: StateFlow<BooksState> = _uiState

    init {
        viewModelScope.launch {
            try {
                val books = repository.getBooks()
                _uiState.value = BooksState(books = books, loading = false)
            } catch (t: Throwable) {
                _uiState.value = BooksState(books = emptyList(), loading = false, error = t.message)
            }
        }
    }
}


