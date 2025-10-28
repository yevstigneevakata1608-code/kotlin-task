package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Book
import com.example.myapplication.domain.repository.PotterRepository

class GetBookByIdUseCase(
    private val repository: PotterRepository
) {
    suspend operator fun invoke(id: String): Result<Book?> {
        return try {
            val book = repository.getBook(id)
            Result.success(book)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
