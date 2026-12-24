package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.MiningMetrics
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Safely checks whether Firebase has valid configuration (google-services.json)
 * without crashing the app at startup when Firebase is not configured.
 */
object FirebaseAvailability {
    fun isAvailable(context: Context): Boolean {
        return try {
            val app = if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseApp.getInstance()
            } else {
                FirebaseApp.initializeApp(context.applicationContext)
            }
            app != null && !app.options.applicationId.isNullOrBlank()
        } catch (_: Throwable) {
            false
        }
    }
}

/**
 * On-device persistence used automatically when Firebase is not configured
 * (e.g., APKs built without google-services.json), so the app opens and runs
 * cleanly without crashing.
 */
class LocalSessionStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isSignedIn(): Boolean = prefs.getBoolean(KEY_SIGNED_IN, false) && loadProfile() != null

    fun loadProfile(): UserProfile? {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return null
        return try {
            val json = JSONObject(raw)
            val uid = json.optString("userId")
            if (uid.isBlank()) return null
            UserProfile(
                userId = uid,
                fullName = json.optString("fullName", "MKT"),
                email = json.optString("email", ""),
                referralCode = json.optString("referralCode", MktRepository.generateReferralCode(uid)),
                referredByCode = json.optString("referredByCode", ""),
                balance = json.optDouble("balance", 0.0),
                totalMined = json.optDouble("totalMined", 0.0),
                teamEarnings = json.optDouble("teamEarnings", 0.0),
                miningActive = json.optBoolean("miningActive", false),
                miningStartedAtMs = json.optLong("miningStartedAtMs", 0L),
                miningEndsAtMs = json.optLong("miningEndsAtMs", 0L),
                lastClaimedAtMs = json.optLong("lastClaimedAtMs", 0L),
                totalSessionsCompleted = json.optLong("totalSessionsCompleted", 0L)
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun saveProfile(profile: UserProfile) {
        val json = JSONObject().apply {
            put("userId", profile.userId)
            put("fullName", profile.fullName)
            put("email", profile.email)
            put("referralCode", profile.referralCode)
            put("referredByCode", profile.referredByCode)
            put("balance", profile.balance)
            put("totalMined", profile.totalMined)
            put("teamEarnings", profile.teamEarnings)
            put("miningActive", profile.miningActive)
            put("miningStartedAtMs", profile.miningStartedAtMs)
            put("miningEndsAtMs", profile.miningEndsAtMs)
            put("lastClaimedAtMs", profile.lastClaimedAtMs)
            put("totalSessionsCompleted", profile.totalSessionsCompleted)
        }
        prefs.edit().putString(KEY_PROFILE, json.toString()).apply()
    }

    private fun hashPassword(email: String, password: String): String {
        val normalized = "${email.trim().lowercase(Locale.US)}::$password"
        val bytes = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        referralCode: String
    ): Result<UserProfile> {
        val cleanName = fullName.trim().take(80)
        val cleanEmail = email.trim().lowercase(Locale.US).take(160)
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Please enter your full name."))
        if (cleanEmail.isEmpty()) return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        if (password.length < 6) return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))

        val existingEmail = prefs.getString(KEY_EMAIL, null)
        if (existingEmail != null && existingEmail.equals(cleanEmail, ignoreCase = true)) {
            return Result.failure(IllegalStateException("An account with this email already exists on this device. Please login instead."))
        }

        val uid = "local_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val myCode = MktRepository.generateReferralCode(uid)
        val profile = UserProfile(
            userId = uid,
            fullName = cleanName,
            email = cleanEmail,
            referralCode = myCode,
            referredByCode = referralCode.trim().uppercase(Locale.US).take(16)
        )
        prefs.edit()
            .putString(KEY_EMAIL, cleanEmail)
            .putString(KEY_PASSWORD_HASH, hashPassword(cleanEmail, password))
            .putBoolean(KEY_SIGNED_IN, true)
            .apply()
        saveProfile(profile)
        return Result.success(profile)
    }

    fun login(email: String, password: String): Result<UserProfile> {
        val cleanEmail = email.trim().lowercase(Locale.US)
        val savedEmail = prefs.getString(KEY_EMAIL, null)
        val savedHash = prefs.getString(KEY_PASSWORD_HASH, null)
        val profile = loadProfile()

        if (savedEmail == null || savedHash == null || profile == null) {
            return Result.failure(IllegalStateException("No account found on this device. Please register first."))
        }
        if (!savedEmail.equals(cleanEmail, ignoreCase = true) || savedHash != hashPassword(cleanEmail, password)) {
            return Result.failure(IllegalArgumentException("Incorrect email or password. Please check and try again."))
        }
        prefs.edit().putBoolean(KEY_SIGNED_IN, true).apply()
        return Result.success(profile)
    }

    fun logout() {
        prefs.edit().putBoolean(KEY_SIGNED_IN, false).apply()
    }

    fun updateFullName(newName: String): Result<UserProfile> {
        val cleaned = newName.trim().take(80)
        if (cleaned.isEmpty()) return Result.failure(IllegalArgumentException("Name cannot be empty."))
        val current = loadProfile() ?: return Result.failure(IllegalStateException("Profile not found."))
        val updated = current.copy(fullName = cleaned)
        saveProfile(updated)
        return Result.success(updated)
    }

    fun startCycle(nowMs: Long = System.currentTimeMillis()): UserProfile? {
        val current = loadProfile() ?: return null
        if (current.miningActive) return current
        val updated = current.copy(
            miningActive = true,
            miningStartedAtMs = nowMs,
            miningEndsAtMs = nowMs + MktRepository.SESSION_DURATION_MS
        )
        saveProfile(updated)
        return updated
    }

    fun claimCycle(nowMs: Long = System.currentTimeMillis()): Pair<UserProfile, Double>? {
        val current = loadProfile() ?: return null
        if (!current.miningActive || nowMs < current.miningEndsAtMs) return null
        val reward = MktRepository.DAILY_REWARD_MKT
        val updated = current.copy(
            miningActive = false,
            miningStartedAtMs = 0L,
            miningEndsAtMs = 0L,
            balance = current.balance + reward,
            totalMined = current.totalMined + reward,
            lastClaimedAtMs = nowMs,
            totalSessionsCompleted = current.totalSessionsCompleted + 1L
        )
        saveProfile(updated)
        appendHistory(
            MiningSessionRecord(
                id = UUID.randomUUID().toString(),
                userId = updated.userId,
                amount = reward,
                startedAtMs = current.miningStartedAtMs,
                completedAtMs = nowMs.coerceAtLeast(current.miningStartedAtMs),
                createdAt = Timestamp(Date(nowMs))
            )
        )
        return updated to reward
    }

    fun loadHistory(): List<MiningSessionRecord> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val completed = obj.optLong("completedAtMs", 0L)
                    add(
                        MiningSessionRecord(
                            id = obj.optString("id"),
                            userId = obj.optString("userId"),
                            amount = obj.optDouble("amount", 0.0),
                            startedAtMs = obj.optLong("startedAtMs", 0L),
                            completedAtMs = completed,
                            createdAt = if (completed > 0L) Timestamp(Date(completed)) else null
                        )
                    )
                }
            }.sortedByDescending { it.completedAtMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun appendHistory(record: MiningSessionRecord) {
        val current = loadHistory().toMutableList()
        current.add(0, record)
        val arr = JSONArray()
        current.take(50).forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("userId", item.userId)
                    put("amount", item.amount)
                    put("startedAtMs", item.startedAtMs)
                    put("completedAtMs", item.completedAtMs)
                }
            )
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun loadMessages(): List<ChatMessage> {
        val raw = prefs.getString(KEY_CHAT, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val ts = obj.optLong("createdAtMs", 0L)
                    add(
                        ChatMessage(
                            id = obj.optString("id"),
                            roomId = "global",
                            senderUid = obj.optString("senderUid"),
                            senderName = obj.optString("senderName", "MKT"),
                            text = obj.optString("text"),
                            badge = obj.optString("badge", "Pioneer"),
                            createdAt = if (ts > 0L) Timestamp(Date(ts)) else null
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun sendMessage(profile: UserProfile, text: String): List<ChatMessage> {
        val cleaned = text.trim().take(400)
        if (cleaned.isEmpty()) return loadMessages()
        val list = loadMessages().toMutableList()
        val now = System.currentTimeMillis()
        list.add(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                roomId = "global",
                senderUid = profile.userId,
                senderName = profile.fullName.ifBlank { "MKT" }.take(50),
                text = cleaned,
                badge = if (profile.miningActive) "Miner" else "Pioneer",
                createdAt = Timestamp(Date(now))
            )
        )
        saveMessages(list.takeLast(80))
        return list.takeLast(80)
    }

    fun deleteMessage(messageId: String): List<ChatMessage> {
        val filtered = loadMessages().filterNot { it.id == messageId }
        saveMessages(filtered)
        return filtered
    }

    private fun saveMessages(messages: List<ChatMessage>) {
        val arr = JSONArray()
        messages.forEach { msg ->
            arr.put(
                JSONObject().apply {
                    put("id", msg.id)
                    put("senderUid", msg.senderUid)
                    put("senderName", msg.senderName)
                    put("text", msg.text)
                    put("badge", msg.badge)
                    put("createdAtMs", msg.createdAt?.toDate()?.time ?: System.currentTimeMillis())
                }
            )
        }
        prefs.edit().putString(KEY_CHAT, arr.toString()).apply()
    }

    fun computeMetrics(profile: UserProfile?, now: Long): MiningMetrics {
        if (profile == null) return MiningMetrics()
        if (!profile.miningActive) {
            return MiningMetrics(displayBalanceMkt = profile.balance)
        }
        val duration = (profile.miningEndsAtMs - profile.miningStartedAtMs)
            .coerceAtLeast(1L)
            .coerceAtMost(MktRepository.SESSION_DURATION_MS)
        val remaining = (profile.miningEndsAtMs - now).coerceAtLeast(0L)
        val elapsed = (now - profile.miningStartedAtMs).coerceIn(0L, duration)
        val progress = (elapsed.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        val accrued = (progress.toDouble() * MktRepository.DAILY_REWARD_MKT)
            .coerceIn(0.0, MktRepository.DAILY_REWARD_MKT)
        return MiningMetrics(
            active = true,
            readyToClaim = remaining == 0L,
            remainingMs = remaining,
            progress = progress,
            liveAccruedMkt = accrued,
            displayBalanceMkt = profile.balance + accrued
        )
    }

    private companion object {
        const val PREFS_NAME = "mkt_local_store"
        const val KEY_SIGNED_IN = "local_signed_in"
        const val KEY_EMAIL = "local_email"
        const val KEY_PASSWORD_HASH = "local_password_hash"
        const val KEY_PROFILE = "local_profile"
        const val KEY_HISTORY = "local_history"
        const val KEY_CHAT = "local_chat"
    }
}
