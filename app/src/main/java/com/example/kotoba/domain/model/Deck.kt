package com.example.kotoba.domain.model

data class Deck(
    val id: String = "",
    val name: String = "",
    val wordIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
)