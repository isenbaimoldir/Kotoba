package com.example.kotoba.domain.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/**
 * Firestore Note Model for SIS7.
 */
data class Note(
    @DocumentId val id: String = "",
    val title: String = "",
    val done: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)
