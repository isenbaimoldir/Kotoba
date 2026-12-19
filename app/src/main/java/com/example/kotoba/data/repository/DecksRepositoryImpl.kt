package com.example.kotoba.data.repository

import com.example.kotoba.domain.model.Deck
import com.example.kotoba.domain.repository.DecksRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DecksRepositoryImpl(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) : DecksRepository {

    private fun decks() = db.collection("users")
        .document(auth.currentUser?.uid ?: "anonymous_user")
        .collection("decks")

    override fun observeDecks(): Flow<List<Deck>> =
        decks().orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Deck::class.java)?.copy(id = doc.id)
                }
            }

    override suspend fun createDeck(name: String) {
        decks().add(Deck(name = name)).await()
    }

    override suspend fun deleteDeck(deckId: String) {
        decks().document(deckId).delete().await()
    }

    override suspend fun addWordToDeck(deckId: String, wordId: String) {
        decks().document(deckId)
            .update("wordIds", FieldValue.arrayUnion(wordId))
            .await()
    }

    override suspend fun removeWordFromDeck(deckId: String, wordId: String) {
        decks().document(deckId)
            .update("wordIds", FieldValue.arrayRemove(wordId))
            .await()
    }
}