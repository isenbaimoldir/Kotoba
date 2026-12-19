package com.example.kotoba.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity for cached JLPT vocabulary words.
 */
@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey val id: String,
    val kanji: String,
    val kana: String,
    val english: String,
    val category: String, // N5, N4, N3, N2, N1
    val isLearned: Boolean = false,
    val imageResId: Int? = null,
)
