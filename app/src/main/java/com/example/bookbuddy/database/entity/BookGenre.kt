package com.example.bookbuddy.database.entity

import androidx.room.Entity

@Entity(
    tableName = "book_genres",
    primaryKeys = ["bookId", "genreId"]
)
data class BookGenre(
    val bookId: Int,
    val genreId: Int
)
