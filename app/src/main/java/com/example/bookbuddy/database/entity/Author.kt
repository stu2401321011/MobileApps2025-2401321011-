package com.example.bookbuddy.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "authors")
data class Author(
    @PrimaryKey
    val name: String,
    @ColumnInfo(defaultValue = "-1")
    val genre: Int = -1, // "other" genre
    val magnum: Int? = null
)
