package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.FakePotterRepository
import com.example.myapplication.data.NetworkPotterRepository
import com.example.myapplication.data.PotterRepository
import com.example.myapplication.model.Spell
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SpellsState(
    val spells: List<Spell> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class SpellsViewModel(
    private val repository: PotterRepository = NetworkPotterRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(SpellsState(loading = true))
    val uiState: StateFlow<SpellsState> = _uiState

    init {
        viewModelScope.launch {
            try {
                val spells = repository.getSpells()
                _uiState.value = SpellsState(spells = spells, loading = false)
            } catch (t: Throwable) {
                _uiState.value = SpellsState(spells = emptyList(), loading = false, error = t.message)
            }
        }
    }
}


