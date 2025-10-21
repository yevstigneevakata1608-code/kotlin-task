package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.House
import com.example.myapplication.domain.repository.PotterRepository

class GetHouseByIdUseCase(
    private val repository: PotterRepository
) {
    suspend operator fun invoke(id: String): Result<House?> {
        return try {
            val house = repository.getHouse(id)
            Result.success(house)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
