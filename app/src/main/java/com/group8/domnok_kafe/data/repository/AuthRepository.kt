package com.group8.domnok_kafe.data.repository

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.group8.domnok_kafe.data.model.User
import com.group8.domnok_kafe.data.model.UserRoles
import kotlinx.coroutines.tasks.await

/**
 * Handles Firebase Authentication and user profile/role lookups in Cloud Firestore.
 */
class AuthRepository(
    private val auth: FirebaseAuth = Firebase.auth,
    private val db: FirebaseFirestore = Firebase.firestore
) {
    private val usersRef = db.collection("users")

    /** Returns the signed-in user's profile and role on launch, or null if not logged in. */
    suspend fun getCurrentUser(): User? {
        val firebaseUser = auth.currentUser ?: return null
        return runCatching {
            usersRef.document(firebaseUser.uid).get().await().toObject(User::class.java)
        }.getOrNull()
    }

    suspend fun login(email: String, password: String): Result<User> = runCatching {
        val normalizedEmail = email.trim()
        val result = auth.signInWithEmailAndPassword(normalizedEmail, password).await()
        val uid = result.user?.uid ?: error("Missing Firebase user ID")
        usersRef.document(uid).get().await().toObject(User::class.java)
            ?: User(
                uid = uid,
                name = normalizedEmail.substringBefore("@"),
                email = normalizedEmail,
                role = UserRoles.CUSTOMER
            )
    }

    suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String
    ): Result<User> = runCatching {
        val normalizedEmail = email.trim()
        val result = auth.createUserWithEmailAndPassword(normalizedEmail, password).await()
        val uid = result.user?.uid ?: error("Registration failed")
        val newUser = User(
            uid = uid,
            name = name.trim(),
            email = normalizedEmail,
            phone = phone.trim().ifBlank { "+855 12 345 678" },
            role = UserRoles.CUSTOMER
        )
        usersRef.document(uid).set(newUser).await()
        newUser
    }

    suspend fun updateProfile(uid: String, name: String, phone: String): Result<Unit> = runCatching {
        usersRef.document(uid).update(
            mapOf(
                "name" to name.trim(),
                "phone" to phone.trim()
            )
        ).await()
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    fun signOut() {
        auth.signOut()
    }
}
