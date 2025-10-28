package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.NetworkPotterRepository
import com.example.myapplication.domain.model.House
import com.example.myapplication.domain.usecase.GetHousesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class HousesState(
    val houses: List<House> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val showErrorDialog: Boolean = false
)

class HousesViewModel(
    private val getHousesUseCase: GetHousesUseCase = GetHousesUseCase(NetworkPotterRepository())
) : ViewModel() {
    private val _uiState = MutableStateFlow(HousesState(loading = true))
    val uiState: StateFlow<HousesState> = _uiState

    init {
        loadHouses()
    }

    fun loadHouses() {
        _uiState.value = _uiState.value.copy(loading = true, error = null)
        viewModelScope.launch {
            getHousesUseCase().fold(
                onSuccess = { houses ->
                    _uiState.value = HousesState(
                        houses = houses,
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
                    _uiState.value = HousesState(
                        houses = emptyList(),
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


