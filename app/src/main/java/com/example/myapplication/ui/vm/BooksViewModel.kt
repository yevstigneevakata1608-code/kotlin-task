package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.NetworkPotterRepository
import com.example.myapplication.domain.model.Book
import com.example.myapplication.domain.usecase.GetBooksUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class BooksState(
    val books: List<Book> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val showErrorDialog: Boolean = false
)

class BooksViewModel(
    private val getBooksUseCase: GetBooksUseCase = GetBooksUseCase(NetworkPotterRepository())
) : ViewModel() {
    private val _uiState = MutableStateFlow(BooksState(loading = true))
    val uiState: StateFlow<BooksState> = _uiState

    init {
        loadBooks()
    }

    fun loadBooks() {
        _uiState.value = _uiState.value.copy(loading = true, error = null)
        viewModelScope.launch {
            getBooksUseCase().fold(
                onSuccess = { books ->
                    _uiState.value = BooksState(
                        books = books,
                        loading = false,
                        error = null
                    )
                },
                onFailure = { exception ->
                    val errorMessage = when (exception) {
                        is UnknownHostException -> "Нет подключения к интернету"
                        is SocketTimeoutException -> "Превышено время ожидания"
                        is IOException -> "Ошибка сети"
                        else -> "Произошла ошибка: ${exception.message}"
                    }
                    _uiState.value = BooksState(
                        books = emptyList(),
                        loading = false,
                        error = errorMessage,
                        showErrorDialog = true
                    )
                }
            )
        }
    }

    fun dismissErrorDialog() {
        _uiState.value = _uiState.value.copy(showErrorDialog = false)
    }
}


