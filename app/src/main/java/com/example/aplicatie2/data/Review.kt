package com.example.aplicatie2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey val bookId: String,
    val reviewText: String
)
