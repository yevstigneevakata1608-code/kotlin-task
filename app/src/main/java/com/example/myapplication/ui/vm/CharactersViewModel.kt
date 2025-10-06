package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import com.example.myapplication.data.FakePotterRepository
import com.example.myapplication.data.PotterRepository
import com.example.myapplication.model.WizardCharacter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class CharactersState(
    val characters: List<WizardCharacter> = emptyList()
)

class CharactersViewModel(
    private val repository: PotterRepository = FakePotterRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(CharactersState(repository.getCharacters()))
    val uiState: StateFlow<CharactersState> = _uiState
}


