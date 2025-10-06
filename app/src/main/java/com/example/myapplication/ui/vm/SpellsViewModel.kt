package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import com.example.myapplication.data.FakePotterRepository
import com.example.myapplication.data.PotterRepository
import com.example.myapplication.model.Spell
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class SpellsState(
    val spells: List<Spell> = emptyList()
)

class SpellsViewModel(
    private val repository: PotterRepository = FakePotterRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(SpellsState(repository.getSpells()))
    val uiState: StateFlow<SpellsState> = _uiState
}


