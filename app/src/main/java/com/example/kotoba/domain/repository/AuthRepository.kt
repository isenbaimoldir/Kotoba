package com.example.kotoba.domain.repository

/**
 * Domain interface for Authentication management.
 */
interface AuthRepository {
    val currentUserId: String?
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(email: String, password: String)
    fun signOut()
}
