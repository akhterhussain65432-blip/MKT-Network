package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val referralCode: String = "",
    val referredByCode: String = "",
    val balance: Double = 0.0,
    val totalMined: Double = 0.0,
    val teamEarnings: Double = 0.0,
    val miningActive: Boolean = false,
    val miningStartedAtMs: Long = 0L,
    val miningEndsAtMs: Long = 0L,
    val lastClaimedAtMs: Long = 0L,
    val totalSessionsCompleted: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralCodeRecord(
    @DocumentId val id: String = "",
    val code: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeamMember(
    @DocumentId val id: String = "",
    val memberUid: String = "",
    val memberName: String = "",
    val active: Boolean = true,
    val bonusEarned: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MiningSessionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val startedAtMs: Long = 0L,
    val completedAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val roomId: String = "global",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val badge: String = "Pioneer",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class PendingRegistration(
    val fullName: String = "",
    val referralCode: String = ""
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
