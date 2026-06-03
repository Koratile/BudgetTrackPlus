package com.example.budgettrackplus.data.repositories

import com.example.budgettrackplus.data.dao.*
import com.example.budgettrackplus.data.entities.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow


class BadgeRepo(private val badgeDao: BadgeDao) {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun addBadge(badge: Badge) {
        badgeDao.insertBadge(badge)

        val remoteBadge = FirestoreBadge(
            userId = badge.userId,
            badgeType = badge.badgeType,
            badgeName = badge.badgeName,
            badgeDescription = badge.badgeDescription,
            badgeIcon = badge.badgeIcon,
            earnedAt = badge.earnedAt,
            progress = badge.progress,
            target = badge.target,
            isEarned = badge.isEarned
        )

        firestore.collection("badges")
            .document(remoteBadge.userId)
            .set(remoteBadge)
    }

    suspend fun getBadges(userId: String, badgeType: String): Badge? =
        badgeDao.getBadge(userId,badgeType   )

    fun getBadgesFromFirebase(userId: String): Flow<List<FirestoreBadge>> = callbackFlow {
        val subscription = firestore.collection("badges")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val badges = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(FirestoreBadge::class.java)?.copy(userId = doc.id)
                } ?: emptyList()
                trySend(badges)
            }
        awaitClose { subscription.remove() }
    }
}
