package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Character
import com.example.myapplication.domain.repository.PotterRepository

class GetCharactersUseCase(
    private val repository: PotterRepository
) {
    suspend operator fun invoke(): Result<List<Character>> {
        return try {
            val characters = repository.getCharacters()
            Result.success(characters)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
