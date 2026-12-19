package com.example.kotoba.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room Database for Kotoba app.
 */
@Database(entities = [WordEntity::class], version = 1, exportSchema = false)
abstract class KotobaDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao

    companion object {
        @Volatile
        private var INSTANCE: KotobaDatabase? = null

        fun getInstance(context: Context): KotobaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KotobaDatabase::class.java,
                    "kotoba_database",
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
