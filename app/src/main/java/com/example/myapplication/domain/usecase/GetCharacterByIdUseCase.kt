package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Character
import com.example.myapplication.domain.repository.PotterRepository

class GetCharacterByIdUseCase(
    private val repository: PotterRepository
) {
    suspend operator fun invoke(id: String): Result<Character?> {
        return try {
            val character = repository.getCharacter(id)
            Result.success(character)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
