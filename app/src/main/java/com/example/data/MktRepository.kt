package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale
import kotlin.math.abs

class MktRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    companion object {
        const val SESSION_DURATION_MS = 24L * 60L * 60L * 1000L
        const val DAILY_REWARD_MKT = 2.0
        const val MINING_SPEED_DISPLAY = 0.08
        const val REFERRAL_BONUS_MKT = 0.5
        const val GLOBAL_CHAT_ROOM = "global"

        fun generateReferralCode(uid: String): String {
            val cleaned = uid.filter { it.isLetterOrDigit() }.uppercase(Locale.US)
            val hash = abs(uid.hashCode()).toString(36).uppercase(Locale.US).padStart(4, '0')
            val suffix = (cleaned.take(3) + hash).take(5).padEnd(5, '7')
            return "MKT$suffix"
        }
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeTeamMembers(userId: String): Flow<List<TeamMember>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed." }
        val path = "users/$uid/teamMembers"
        emitAll(
            db.collection("users").document(uid).collection("teamMembers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TeamMember::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMiningHistory(userId: String): Flow<List<MiningSessionRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed." }
        val path = "users/$uid/miningHistory"
        emitAll(
            db.collection("users").document(uid).collection("miningHistory")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MiningSessionRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeGlobalChat(): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        val path = "chatRooms/$GLOBAL_CHAT_ROOM/messages"
        emitAll(
            db.collection("chatRooms").document(GLOBAL_CHAT_ROOM)
                .collection("messages")
                .whereEqualTo("roomId", GLOBAL_CHAT_ROOM)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                        .takeLast(80)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(pending: PendingRegistration?): Result<UserProfile> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val user = auth.currentUser
                ?: return Result.failure(IllegalStateException("Not signed in."))
            val uid = user.uid
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path

            val existingSnap = userRef.get().await()
            if (existingSnap.exists()) {
                val existing = existingSnap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existing != null) {
                    return Result.success(existing)
                }
            }

            val cleanName = (pending?.fullName?.trim().takeUnless { it.isNullOrBlank() }
                ?: user.displayName?.trim().takeUnless { it.isNullOrBlank() }
                ?: "MKT")
                .take(80)
            val cleanEmail = (user.email ?: "").take(160)
            val myCode = generateReferralCode(uid)
            val enteredRefCode = pending?.referralCode
                ?.trim()
                ?.uppercase(Locale.US)
                ?.filter { it.isLetterOrDigit() }
                ?.take(16)
                .orEmpty()

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "fullName" to cleanName,
                "email" to cleanEmail,
                "referralCode" to myCode,
                "balance" to 0.0,
                "totalMined" to 0.0,
                "teamEarnings" to 0.0,
                "miningActive" to false,
                "miningStartedAtMs" to 0L,
                "miningEndsAtMs" to 0L,
                "lastClaimedAtMs" to 0L,
                "totalSessionsCompleted" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (enteredRefCode.length in 4..16 && enteredRefCode != myCode) {
                payload["referredByCode"] = enteredRefCode
            }

            userRef.set(payload).await()

            // Publish non-PII referral code lookup document
            val refDocRef = db.collection("referralCodes").document(myCode)
            try {
                if (!refDocRef.get().await().exists()) {
                    refDocRef.set(
                        mapOf(
                            "code" to myCode,
                            "ownerUid" to uid,
                            "ownerName" to cleanName,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, refDocRef.path)
            }

            // If user joined via a valid referral code, register them in the referrer's team
            if (enteredRefCode.length in 4..16 && enteredRefCode != myCode) {
                registerWithReferrer(enteredRefCode, uid, cleanName)
            }

            val created = userRef.get().await().toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: UserProfile(
                userId = uid,
                fullName = cleanName,
                email = cleanEmail,
                referralCode = myCode,
                referredByCode = enteredRefCode
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun registerWithReferrer(code: String, memberUid: String, memberName: String) {
        val lookupPath = "referralCodes/$code"
        try {
            val codeSnap = db.collection("referralCodes").document(code).get().await()
            val ownerUid = codeSnap.getString("ownerUid") ?: return
            if (ownerUid.isBlank() || ownerUid == memberUid) return
            val teamDoc = db.collection("users").document(ownerUid)
                .collection("teamMembers").document(memberUid)
            teamDoc.set(
                mapOf(
                    "memberUid" to memberUid,
                    "memberName" to memberName.take(80),
                    "active" to true,
                    "bonusEarned" to REFERRAL_BONUS_MKT,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, lookupPath)
        }
    }

    suspend fun startMiningSession(currentProfile: UserProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            check(uid == currentProfile.userId) { "Signed-in user changed." }
            if (currentProfile.miningActive) {
                return Result.success(Unit)
            }
            val nowMs = System.currentTimeMillis()
            val endMs = nowMs + SESSION_DURATION_MS
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "miningActive" to true,
                    "miningStartedAtMs" to nowMs,
                    "miningEndsAtMs" to endMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimMiningReward(currentProfile: UserProfile): Result<Double> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            check(uid == currentProfile.userId) { "Signed-in user changed." }
            if (!currentProfile.miningActive) {
                return Result.failure(IllegalStateException("No active MKT Chain cycle to credit."))
            }
            val nowMs = System.currentTimeMillis()
            if (nowMs < currentProfile.miningEndsAtMs) {
                return Result.failure(IllegalStateException("Your 24-hour MKT Chain cycle is still running."))
            }

            // Cap strictly at 2.0 MKT tokens per 24-hour session
            val reward = DAILY_REWARD_MKT
            val newBalance = currentProfile.balance + reward
            val newTotalMined = currentProfile.totalMined + reward
            val newSessions = currentProfile.totalSessionsCompleted + 1L

            val userRef = db.collection("users").document(uid)
            val historyRef = userRef.collection("miningHistory").document()
            docPath = userRef.path

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "miningActive" to false,
                    "miningStartedAtMs" to 0L,
                    "miningEndsAtMs" to 0L,
                    "balance" to newBalance,
                    "totalMined" to newTotalMined,
                    "lastClaimedAtMs" to nowMs,
                    "totalSessionsCompleted" to newSessions,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                historyRef,
                mapOf(
                    "userId" to uid,
                    "amount" to reward,
                    "startedAtMs" to currentProfile.miningStartedAtMs,
                    "completedAtMs" to nowMs.coerceAtLeast(currentProfile.miningStartedAtMs),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(reward)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncTeamEarnings(currentProfile: UserProfile, verifiedTeamSum: Double): Result<Unit> {
        val delta = verifiedTeamSum - currentProfile.teamEarnings
        if (delta <= 0.0001 || delta > 50.0) return Result.success(Unit)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            check(uid == currentProfile.userId) { "Signed-in user changed." }
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "teamEarnings" to verifiedTeamSum,
                    "balance" to (currentProfile.balance + delta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateFullName(newName: String): Result<Unit> {
        val cleaned = newName.trim()
        if (cleaned.isEmpty() || cleaned.length > 80) {
            return Result.failure(IllegalArgumentException("Name must be 1 to 80 characters."))
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "fullName" to cleaned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendChatMessage(senderName: String, text: String, badge: String): Result<Unit> {
        val cleaned = text.trim()
        if (cleaned.isEmpty() || cleaned.length > 400) {
            return Result.failure(IllegalArgumentException("Message must be 1 to 400 characters."))
        }
        val safeBadge = when (badge) {
            "Team Lead", "Miner", "Pioneer" -> badge
            else -> "Pioneer"
        }
        var docPath = "chatRooms/$GLOBAL_CHAT_ROOM/messages"
        return try {
            val uid = requireUserId()
            val msgRef = db.collection("chatRooms").document(GLOBAL_CHAT_ROOM)
                .collection("messages").document()
            docPath = msgRef.path
            msgRef.set(
                mapOf(
                    "roomId" to GLOBAL_CHAT_ROOM,
                    "senderUid" to uid,
                    "senderName" to senderName.trim().ifBlank { "MKT" }.take(50),
                    "text" to cleaned,
                    "badge" to safeBadge,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteChatMessage(messageId: String): Result<Unit> {
        var docPath = "chatRooms/$GLOBAL_CHAT_ROOM/messages/$messageId"
        return try {
            requireUserId()
            require(messageId.isNotBlank()) { "Message ID required." }
            val ref = db.collection("chatRooms").document(GLOBAL_CHAT_ROOM)
                .collection("messages").document(messageId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        uid: String,
        operationType: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val ex = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, operationType, path)
        }
    }
}
