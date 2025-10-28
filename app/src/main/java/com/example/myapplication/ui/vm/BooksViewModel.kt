package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.NetworkPotterRepository
import com.example.myapplication.data.local.BooksFilters
import com.example.myapplication.di.AppDI
import com.example.myapplication.domain.model.Book
import com.example.myapplication.domain.usecase.GetBooksUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class BooksState(
    val books: List<Book> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val showErrorDialog: Boolean = false,
    val filters: BooksFilters = BooksFilters()
)

class BooksViewModel(
    private val getBooksUseCase: GetBooksUseCase = GetBooksUseCase(NetworkPotterRepository())
) : ViewModel() {
    private val _uiState = MutableStateFlow(BooksState(loading = true))
    val uiState: StateFlow<BooksState> = _uiState

    init {
        // Observe filters and reload on change
        viewModelScope.launch {
            AppDI.filtersDataStore.booksFilters.collectLatest { f ->
                loadBooks(f)
            }
        }
    }

    private fun applyFilters(input: List<Book>, filters: BooksFilters): List<Book> {
        var out = input
        if (filters.search.isNotBlank()) {
            val q = filters.search.trim().lowercase()
            out = out.filter { it.title.lowercase().contains(q) || it.originalTitle.lowercase().contains(q) }
        }
        if (filters.minPages > 0) {
            out = out.filter { it.pages >= filters.minPages }
        }
        return out
    }

    fun loadBooks(filters: BooksFilters = _uiState.value.filters) {
        _uiState.value = _uiState.value.copy(loading = true, error = null, filters = filters)
        viewModelScope.launch {
            getBooksUseCase().fold(
                onSuccess = { books ->
                    _uiState.value = BooksState(
                        books = applyFilters(books, filters),
                        loading = false,
                        error = null,
                        filters = filters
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
                        showErrorDialog = true,
                        filters = filters
                    )
                }
            )
        }
    }

    fun dismissErrorDialog() {
        _uiState.value = _uiState.value.copy(showErrorDialog = false)
    }
}


