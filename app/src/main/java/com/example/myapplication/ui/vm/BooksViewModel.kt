package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import com.example.myapplication.data.FakePotterRepository
import com.example.myapplication.data.PotterRepository
import com.example.myapplication.model.Book
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class BooksState(
    val books: List<Book> = emptyList()
)

class BooksViewModel(
    private val repository: PotterRepository = FakePotterRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(BooksState(repository.getBooks()))
    val uiState: StateFlow<BooksState> = _uiState
}


