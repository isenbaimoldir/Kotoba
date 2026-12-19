package com.example.kotoba.data.repository

import android.content.Context
import com.example.kotoba.R
import com.example.kotoba.data.local.WordDao
import com.example.kotoba.data.local.WordEntity
import com.example.kotoba.domain.model.Word
import com.example.kotoba.domain.repository.WordRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Room and Firestore implementation of [WordRepository].
 */
class WordRepositoryImpl(
    private val wordDao: WordDao,
    private val context: Context,
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) : WordRepository {

    override suspend fun getItems(): List<Word> = withContext(Dispatchers.IO) {
        seedDatabaseIfNeeded()
        val entities = wordDao.getWords()

        val uid = auth.currentUser?.uid
        val remoteProgress = mutableMapOf<String, Boolean>()

        if (uid != null) {
            try {
                val snapshot = db.collection("users")
                    .document(uid)
                    .collection("progress")
                    .get()
                    .await()
                for (doc in snapshot.documents) {
                    val isLearned = doc.getBoolean("isLearned") ?: false
                    remoteProgress[doc.id] = isLearned
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Sync remote progress into Room when signed in
        entities.map { entity ->
            val syncedLearned = if (uid != null) {
                remoteProgress[entity.id] ?: false
            } else {
                entity.isLearned
            }
            if (syncedLearned != entity.isLearned) {
                wordDao.updateLearned(entity.id, syncedLearned)
            }
            entity.copy(isLearned = syncedLearned).toDomain()
        }
    }

    override fun observeItems(): Flow<List<Word>> {
        return wordDao.observeWords().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun toggleLearned(wordId: String, isLearned: Boolean) = withContext(Dispatchers.IO) {
        wordDao.updateLearned(wordId, isLearned)

        val uid = auth.currentUser?.uid
        if (uid != null) {
            try {
                db.collection("users").document(uid)
                    .collection("progress")
                    .document(wordId)
                    .set(mapOf("isLearned" to isLearned), SetOptions.merge())
                    .await()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun seedDatabaseIfNeeded() {
        val count = wordDao.getCount()
        if (count == 0) {
            val levels = listOf("n5" to "N5", "n4" to "N4", "n3" to "N3", "n2" to "N2", "n1" to "N1")
            val allWords = mutableListOf<WordEntity>()
            var idCounter = 1

            for ((fileName, level) in levels) {
                try {
                    val inputStream = context.assets.open("$fileName.csv")
                    val reader = BufferedReader(InputStreamReader(inputStream))
                    val lines = reader.readLines()
                    val dataLines = if (lines.isNotEmpty() && lines[0].contains("expression")) lines.drop(1) else lines

                    for (line in dataLines) {
                        if (line.isBlank()) continue
                        val tokens = parseCsvLine(line)
                        if (tokens.size >= 3) {
                            val expression = tokens[0].trim()
                            val reading = tokens[1].trim()
                            val meaning = tokens[2].trim()

                            allWords.add(
                                WordEntity(
                                    id = idCounter.toString(),
                                    kanji = expression,
                                    kana = reading,
                                    english = meaning,
                                    category = level,
                                    isLearned = false,
                                    imageResId = when (level) {
                                        "N5" -> R.drawable.ic_cat
                                        "N4" -> R.drawable.ic_dog
                                        "N3" -> R.drawable.ic_food
                                        else -> R.drawable.ic_water
                                    },
                                ),
                            )
                            idCounter++
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            if (allWords.isNotEmpty()) {
                wordDao.insertWords(allWords)
            }
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var inQuotes = false
        val sb = StringBuilder()
        for (char in line) {
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result.add(sb.toString())
                    sb.clear()
                }
                else -> sb.append(char)
            }
        }
        result.add(sb.toString())
        return result
    }

    private fun WordEntity.toDomain() = Word(
        id = id,
        kanji = kanji,
        kana = kana,
        english = english,
        category = category,
        isLearned = isLearned,
        imageResId = imageResId,
    )
}