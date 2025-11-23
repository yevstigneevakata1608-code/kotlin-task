package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.NetworkPotterRepository
import com.example.myapplication.domain.model.Spell
import com.example.myapplication.domain.usecase.GetSpellsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class SpellsState(
    val spells: List<Spell> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val showErrorDialog: Boolean = false
)

class SpellsViewModel(
    private val getSpellsUseCase: GetSpellsUseCase = GetSpellsUseCase(NetworkPotterRepository())
) : ViewModel() {
    private val _uiState = MutableStateFlow(SpellsState(loading = true))
    val uiState: StateFlow<SpellsState> = _uiState

    init {
        loadSpells()
    }

    fun loadSpells() {
        _uiState.value = _uiState.value.copy(loading = true, error = null)
        viewModelScope.launch {
            getSpellsUseCase().fold(
                onSuccess = { spells ->
                    _uiState.value = SpellsState(
                        spells = spells,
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
                    _uiState.value = SpellsState(
                        spells = emptyList(),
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


