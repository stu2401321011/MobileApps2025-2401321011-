package com.example.bookbuddy.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "books",
    indices = [Index("author"), Index("genre"), Index("date")]
)
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    @ColumnInfo(defaultValue = "Unknown")
    val author: String? = "Unknown",
    @ColumnInfo(defaultValue = "-1")
    val genre: Int = -1,
    val rating: Double? = null,
    val review: String? = null,
    @ColumnInfo(defaultValue = "downloaded")
    val status: BookStatus = BookStatus.DOWNLOADED,
    val date: Long = 0L, // Epoch days (or YYYYMMDD) representing day/month/year without time
    val favourite: Boolean = false,
    val imgpath: String = ""
)
