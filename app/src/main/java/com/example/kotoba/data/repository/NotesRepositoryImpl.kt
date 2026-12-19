package com.example.kotoba.data.repository

import com.example.kotoba.domain.model.Note
import com.example.kotoba.domain.repository.NotesRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Firestore implementation of [NotesRepository].
 */
class NotesRepositoryImpl(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) : NotesRepository {

    private fun notes() = db.collection("users")
        .document(auth.currentUser?.uid ?: "anonymous_user")
        .collection("notes")

    override fun observe(): Flow<List<Note>> =
        notes().orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { it.toObjects(Note::class.java) }

    override suspend fun add(title: String) {
        notes().add(Note(title = title)).await()
    }

    override suspend fun setDone(id: String, done: Boolean) {
        notes().document(id).update("done", done).await()
    }

    override suspend fun delete(id: String) {
        notes().document(id).delete().await()
    }
}
