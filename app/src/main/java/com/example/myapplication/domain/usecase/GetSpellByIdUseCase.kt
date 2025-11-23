package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Spell
import com.example.myapplication.domain.repository.PotterRepository

class GetSpellByIdUseCase(
    private val repository: PotterRepository
) {
    suspend operator fun invoke(id: String): Result<Spell?> {
        return try {
            val spell = repository.getSpell(id)
            Result.success(spell)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
