package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.NetworkPotterRepository
import com.example.myapplication.domain.model.Character
import com.example.myapplication.domain.usecase.GetCharactersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class CharactersState(
    val characters: List<Character> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val showErrorDialog: Boolean = false
)

class CharactersViewModel(
    private val getCharactersUseCase: GetCharactersUseCase = GetCharactersUseCase(NetworkPotterRepository())
) : ViewModel() {
    private val _uiState = MutableStateFlow(CharactersState(loading = true))
    val uiState: StateFlow<CharactersState> = _uiState

    init {
        loadCharacters()
    }

    fun loadCharacters() {
        _uiState.value = _uiState.value.copy(loading = true, error = null)
        viewModelScope.launch {
            getCharactersUseCase().fold(
                onSuccess = { characters ->
                    _uiState.value = CharactersState(
                        characters = characters,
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
                    _uiState.value = CharactersState(
                        characters = emptyList(),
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


