package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.FakePotterRepository
import com.example.myapplication.data.NetworkPotterRepository
import com.example.myapplication.data.PotterRepository
import com.example.myapplication.model.House
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HousesState(
    val houses: List<House> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class HousesViewModel(
    private val repository: PotterRepository = NetworkPotterRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(HousesState(loading = true))
    val uiState: StateFlow<HousesState> = _uiState

    init {
        viewModelScope.launch {
            try {
                val houses = repository.getHouses()
                _uiState.value = HousesState(houses = houses, loading = false)
            } catch (t: Throwable) {
                _uiState.value = HousesState(houses = emptyList(), loading = false, error = t.message)
            }
        }
    }
}


