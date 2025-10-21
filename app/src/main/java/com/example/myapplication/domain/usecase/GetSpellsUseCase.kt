package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Spell
import com.example.myapplication.domain.repository.PotterRepository

class GetSpellsUseCase(
    private val repository: PotterRepository
) {
    suspend operator fun invoke(): Result<List<Spell>> {
        return try {
            val spells = repository.getSpells()
            Result.success(spells)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
