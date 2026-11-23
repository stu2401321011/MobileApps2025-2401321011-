package com.example.bookbuddy.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "genres")
data class Genre(
    @PrimaryKey
    val subId: Int,
    val mainId: Int? = null, // null means main genre category
    val name: String
)
