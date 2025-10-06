package com.example.myapplication.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.FakePotterRepository
import com.example.myapplication.data.NetworkPotterRepository
import com.example.myapplication.data.PotterRepository
import com.example.myapplication.model.WizardCharacter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CharactersState(
    val characters: List<WizardCharacter> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class CharactersViewModel(
    private val repository: PotterRepository = NetworkPotterRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(CharactersState(loading = true))
    val uiState: StateFlow<CharactersState> = _uiState

    init {
        viewModelScope.launch {
            try {
                val characters = repository.getCharacters()
                _uiState.value = CharactersState(characters = characters, loading = false)
            } catch (t: Throwable) {
                _uiState.value = CharactersState(characters = emptyList(), loading = false, error = t.message)
            }
        }
    }
}


