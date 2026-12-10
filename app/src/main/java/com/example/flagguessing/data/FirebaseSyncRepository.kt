package com.example.flagguessing.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirebaseSyncRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    init {
        if (auth.currentUser == null) {
            auth.signInAnonymously().addOnFailureListener { e ->
                Log.e("FirebaseSync", "Anonymous auth failed", e)
            }
        }
    }

    suspend fun syncUserDataToCloud(
        totalCoins: Int,
        hints: Int,
        highScores: Map<String, Int>,
        mistakes: Map<String, Int>
    ) {
        val userId = auth.currentUser?.uid ?: return
        val userDocData = mapOf(
            "totalCoins" to totalCoins,
            "hints" to hints,
            "highScores" to highScores,
            "mistakes" to mistakes,
            "lastUpdated" to System.currentTimeMillis()
        )

        try {
            firestore.collection("users").document(userId)
                .set(userDocData, SetOptions.merge())
                .await()
            Log.d("FirebaseSync", "UserData synced successfully to Firestore")
        } catch (e: Exception) {
            Log.e("FirebaseSync", "Failed to sync user data", e)
        }
    }
}
