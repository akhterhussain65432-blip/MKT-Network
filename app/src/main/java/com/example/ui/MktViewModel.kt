package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatMessage
import com.example.data.MiningSessionRecord
import com.example.data.MktRepository
import com.example.data.PendingRegistration
import com.example.data.TeamMember
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MiningMetrics(
    val active: Boolean = false,
    val readyToClaim: Boolean = false,
    val remainingMs: Long = 0L,
    val progress: Float = 0f,
    val liveAccruedMkt: Double = 0.0,
    val displayBalanceMkt: Double = 0.0
)

class MktViewModel(
    private val repository: MktRepository,
    private val currentUserId: String,
    initialRegistration: PendingRegistration?
) : ViewModel() {

    private val _nowMs = MutableStateFlow(System.currentTimeMillis())
    val nowMs: StateFlow<Long> = _nowMs.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _rewardCelebration = MutableStateFlow<Double?>(null)
    val rewardCelebration: StateFlow<Double?> = _rewardCelebration.asStateFlow()

    private var teamSyncInFlight = false
    private var autoCycleInFlight = false
    private var lastAutoAttemptFailedAtMs = 0L

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> handleFlowError(error, "profile") }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val teamState: StateFlow<UiState<List<TeamMember>>> = repository.observeTeamMembers(currentUserId)
        .map<List<TeamMember>, UiState<List<TeamMember>>> { UiState.Success(it) }
        .catch { error -> handleFlowError(error, "team") }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val historyState: StateFlow<UiState<List<MiningSessionRecord>>> =
        repository.observeMiningHistory(currentUserId)
            .map<List<MiningSessionRecord>, UiState<List<MiningSessionRecord>>> { UiState.Success(it) }
            .catch { error -> handleFlowError(error, "history") }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val chatState: StateFlow<UiState<List<ChatMessage>>> = repository.observeGlobalChat()
        .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
        .catch { error -> handleFlowError(error, "chat") }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            val res = repository.ensureUserProfile(initialRegistration)
            res.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to initialize profile."
            }
        }
        viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                _nowMs.value = now
                val pState = profileState.value
                if (pState is UiState.Success && pState.data != null) {
                    maybeRunAutoMktChainCycle(pState.data, now)
                }
                delay(1000L)
            }
        }
        viewModelScope.launch {
            teamState.collect { tState ->
                val pState = profileState.value
                if (tState is UiState.Success && pState is UiState.Success && pState.data != null) {
                    val sum = tState.data.sumOf { it.bonusEarned }
                    if (sum > pState.data.teamEarnings + 0.0001 && !teamSyncInFlight) {
                        teamSyncInFlight = true
                        try {
                            repository.syncTeamEarnings(pState.data, sum)
                        } finally {
                            teamSyncInFlight = false
                        }
                    }
                }
            }
        }
    }

    fun computeMetrics(profile: UserProfile?, now: Long): MiningMetrics {
        if (profile == null) return MiningMetrics()
        if (!profile.miningActive) {
            return MiningMetrics(
                active = false,
                readyToClaim = false,
                remainingMs = 0L,
                progress = 0f,
                liveAccruedMkt = 0.0,
                displayBalanceMkt = profile.balance
            )
        }
        val duration = (profile.miningEndsAtMs - profile.miningStartedAtMs)
            .coerceAtLeast(1L)
            .coerceAtMost(MktRepository.SESSION_DURATION_MS)
        val remaining = (profile.miningEndsAtMs - now).coerceAtLeast(0L)
        val elapsed = (now - profile.miningStartedAtMs).coerceIn(0L, duration)
        val progress = (elapsed.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        val accrued = (progress.toDouble() * MktRepository.DAILY_REWARD_MKT)
            .coerceIn(0.0, MktRepository.DAILY_REWARD_MKT)
        val ready = remaining == 0L
        return MiningMetrics(
            active = true,
            readyToClaim = ready,
            remainingMs = remaining,
            progress = progress,
            liveAccruedMkt = accrued,
            displayBalanceMkt = profile.balance + accrued
        )
    }

    private suspend fun maybeRunAutoMktChainCycle(profile: UserProfile, now: Long) {
        if (autoCycleInFlight || _isBusy.value) return
        if (lastAutoAttemptFailedAtMs > 0L && (now - lastAutoAttemptFailedAtMs) < AUTO_RETRY_COOLDOWN_MS) {
            return
        }
        when {
            profile.miningActive && now >= profile.miningEndsAtMs -> {
                autoCycleInFlight = true
                try {
                    val result = repository.claimMiningReward(profile)
                    result.onSuccess { amount ->
                        lastAutoAttemptFailedAtMs = 0L
                        _rewardCelebration.value = amount
                        _actionMessage.value = "Claimed +${"%.2f".format(amount)} MKT! Next 24h cycle starting automatically."
                    }.onFailure {
                        lastAutoAttemptFailedAtMs = System.currentTimeMillis()
                    }
                } finally {
                    autoCycleInFlight = false
                }
            }
            !profile.miningActive -> {
                autoCycleInFlight = true
                try {
                    val result = repository.startMiningSession(profile)
                    result.onSuccess {
                        lastAutoAttemptFailedAtMs = 0L
                        _nowMs.value = System.currentTimeMillis()
                    }.onFailure {
                        lastAutoAttemptFailedAtMs = System.currentTimeMillis()
                    }
                } finally {
                    autoCycleInFlight = false
                }
            }
        }
    }

    fun onMiningButtonTapped(profile: UserProfile) {
        if (_isBusy.value || autoCycleInFlight) return
        val metrics = computeMetrics(profile, _nowMs.value)
        when {
            !metrics.active -> startMining(profile)
            metrics.readyToClaim -> claimReward(profile)
            else -> _actionMessage.value = "MKT Claim Token is active. 2.00 MKT is credited automatically every 24 hours."
        }
    }

    private fun startMining(profile: UserProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.startMiningSession(profile)
            result.onSuccess {
                lastAutoAttemptFailedAtMs = 0L
                _nowMs.value = System.currentTimeMillis()
                _actionMessage.value = "MKT Claim Token started! Earning 0.08 MKT/hr for the next 24 hours."
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not start MKT Claim Token cycle."
            }
            _isBusy.value = false
        }
    }

    private fun claimReward(profile: UserProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.claimMiningReward(profile)
            result.onSuccess { amount ->
                lastAutoAttemptFailedAtMs = 0L
                _rewardCelebration.value = amount
                _actionMessage.value = "Claimed +${"%.2f".format(amount)} MKT! Next 24h cycle continues automatically."
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not claim MKT tokens."
            }
            _isBusy.value = false
        }
    }

    fun updateFullName(newName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateFullName(newName)
            result.onSuccess {
                _actionMessage.value = "Display name updated."
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to update name."
            }
            _isBusy.value = false
        }
    }

    fun sendMessage(profile: UserProfile, text: String, teamCount: Int) {
        val badge = when {
            teamCount >= 3 -> "Team Lead"
            profile.miningActive -> "Miner"
            else -> "Pioneer"
        }
        viewModelScope.launch {
            val result = repository.sendChatMessage(profile.fullName, text, badge)
            result.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to send message."
            }
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            val result = repository.deleteChatMessage(messageId)
            result.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to delete message."
            }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun dismissCelebration() {
        _rewardCelebration.value = null
    }

    fun showMessage(msg: String) {
        _actionMessage.value = msg
    }

    private suspend fun <T> kotlinx.coroutines.flow.FlowCollector<UiState<T>>.handleFlowError(
        error: Throwable,
        tag: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $tag", rootError)
        emit(UiState.Error(rootError.message ?: "Unable to sync $tag."))
    }

    private companion object {
        const val TAG = "MktVM"
        const val STOP_TIMEOUT_MS = 5000L
        const val AUTO_RETRY_COOLDOWN_MS = 30_000L
    }
}
