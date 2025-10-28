package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Book
import com.example.myapplication.domain.repository.PotterRepository

class GetBooksUseCase(
    private val repository: PotterRepository
) {
    suspend operator fun invoke(): Result<List<Book>> {
        return try {
            val books = repository.getBooks()
            Result.success(books)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
