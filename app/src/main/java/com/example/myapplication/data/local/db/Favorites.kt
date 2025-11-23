package com.example.myapplication.data.local.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorite_books")
data class FavoriteBook(
    @PrimaryKey val id: String,
    val title: String,
    val cover: String
)

@Dao
interface FavoriteBookDao {
    @Query("SELECT * FROM favorite_books")
    fun observeAll(): Flow<List<FavoriteBook>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FavoriteBook)

    @Query("DELETE FROM favorite_books WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_books WHERE id = :id)")
    fun observeIsFavorite(id: String): Flow<Boolean>
}

@Database(entities = [FavoriteBook::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteBookDao(): FavoriteBookDao
}


