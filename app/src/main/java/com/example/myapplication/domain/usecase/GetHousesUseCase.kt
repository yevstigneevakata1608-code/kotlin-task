package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.House
import com.example.myapplication.domain.repository.PotterRepository

class GetHousesUseCase(
    private val repository: PotterRepository
) {
    suspend operator fun invoke(): Result<List<House>> {
        return try {
            val houses = repository.getHouses()
            Result.success(houses)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
