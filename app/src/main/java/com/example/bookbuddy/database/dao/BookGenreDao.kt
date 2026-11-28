package com.example.bookbuddy.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.bookbuddy.database.entity.BookGenre
import kotlinx.coroutines.flow.Flow

@Dao
interface BookGenreDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookGenre(bookGenre: BookGenre)

    @Delete
    suspend fun deleteBookGenre(bookGenre: BookGenre)

    @Query("SELECT * FROM book_genres")
    fun getAllBookGenres(): Flow<List<BookGenre>>

    @Query("SELECT genreId FROM book_genres WHERE bookId = :bookId")
    fun getGenresForBook(bookId: Int): Flow<List<Int>>

    @Query("SELECT bookId FROM book_genres WHERE genreId = :genreId")
    fun getBooksForGenre(genreId: Int): Flow<List<Int>>
}
