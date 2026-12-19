package com.example.kotoba.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for vocabulary words returning Flow.
 */
@Dao
interface WordDao {
    @Query("SELECT * FROM words")
    fun observeWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words")
    suspend fun getWords(): List<WordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<WordEntity>): List<Long>

    @Query("UPDATE words SET isLearned = :isLearned WHERE id = :id")
    suspend fun updateLearned(id: String, isLearned: Boolean): Int

    @Query("SELECT COUNT(*) FROM words")
    suspend fun getCount(): Int
}
