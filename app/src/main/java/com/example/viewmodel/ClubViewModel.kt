package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveScreen
import com.example.data.ClubRepository
import com.example.data.GameType
import com.example.data.LedgerEntity
import com.example.data.MissionProgressEntity
import com.example.data.NavTab
import com.example.data.OtpChallenge
import com.example.data.OtpManager
import com.example.data.OtpVerifyResult
import com.example.data.PlayerEntity
import com.example.data.TournamentScoreEntity
import com.example.data.TournamentUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthStep {
    PHONE_ENTRY,
    OTP_VERIFY,
    ONBOARDING
}

data class ClubUiState(
    val initializing: Boolean = true,
    val isAuthenticated: Boolean = false,
    val authStep: AuthStep = AuthStep.PHONE_ENTRY,
    val countryCode: String = "+91",
    val phoneDigits: String = "",
    val otpChallenge: OtpChallenge? = null,
    val otpInput: String = "",
    val otpSecondsLeft: Int = 0,
    val authError: String? = null,
    val onboardingName: String = "",
    val onboardingAvatarId: Int = 0,
    val activeTab: NavTab = NavTab.GAMES,
    val activeScreen: ActiveScreen = ActiveScreen.Lobby,
    val player: PlayerEntity? = null,
    val ledger: List<LedgerEntity> = emptyList(),
    val missions: List<MissionProgressEntity> = emptyList(),
    val tournaments: List<TournamentUi> = emptyList(),
    val hapticsEnabled: Boolean = true,
    val snackMessage: String? = null,
    val recentCricketMultipliers: List<Double> = emptyList()
) {
    val canClaimDailyCheckIn: Boolean
        get() = player != null && player.lastDailyCheckInEpochDay != ClubRepository.currentEpochDay()
}

class ClubViewModel(private val repository: ClubRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ClubUiState())
    val uiState: StateFlow<ClubUiState> = _uiState.asStateFlow()

    private var playerJob: Job? = null
    private var ledgerJob: Job? = null
    private var missionJob: Job? = null
    private var tournamentJob: Job? = null
    private var otpTimerJob: Job? = null
    private var latestScores: List<TournamentScoreEntity> = emptyList()

    init {
        viewModelScope.launch {
            val savedPhone = repository.getActivePhone()
            repository.hapticsEnabledFlow.collect { enabled ->
                _uiState.update { it.copy(hapticsEnabled = enabled) }
                if (_uiState.value.initializing) {
                    if (!savedPhone.isNullOrBlank()) {
                        attachPlayerStreams(savedPhone, navigateToOnboardingIfNeeded = true)
                    } else {
                        _uiState.update { it.copy(initializing = false, isAuthenticated = false) }
                    }
                }
            }
        }
    }

    private fun attachPlayerStreams(phone: String, navigateToOnboardingIfNeeded: Boolean) {
        playerJob?.cancel()
        ledgerJob?.cancel()
        missionJob?.cancel()
        tournamentJob?.cancel()

        viewModelScope.launch { repository.ensureTodayMissions(phone) }

        playerJob = viewModelScope.launch {
            repository.observePlayer(phone).collect { player ->
                if (player == null) {
                    _uiState.update { it.copy(initializing = false, isAuthenticated = false, player = null) }
                } else {
                    val tourneys = repository.buildTournamentUiList(player, latestScores)
                    _uiState.update { cur ->
                        val nextStep = if (navigateToOnboardingIfNeeded && !player.onboardingComplete) {
                            AuthStep.ONBOARDING
                        } else {
                            cur.authStep
                        }
                        cur.copy(
                            initializing = false,
                            isAuthenticated = player.onboardingComplete,
                            authStep = nextStep,
                            player = player,
                            onboardingName = cur.onboardingName.ifEmpty { player.displayName },
                            onboardingAvatarId = if (cur.authStep == AuthStep.ONBOARDING) cur.onboardingAvatarId else player.avatarId,
                            tournaments = tourneys
                        )
                    }
                }
            }
        }
        ledgerJob = viewModelScope.launch {
            repository.observeLedger(phone).collect { entries ->
                _uiState.update { it.copy(ledger = entries) }
            }
        }
        missionJob = viewModelScope.launch {
            repository.observeMissions(phone).collect { items ->
                _uiState.update { it.copy(missions = items) }
            }
        }
        tournamentJob = viewModelScope.launch {
            repository.observeTournamentScores(phone).collect { scores ->
                latestScores = scores
                val p = _uiState.value.player
                if (p != null) {
                    _uiState.update { it.copy(tournaments = repository.buildTournamentUiList(p, scores)) }
                }
            }
        }
    }

    // --- Auth / OTP Actions ---
    fun setCountryCode(code: String) {
        _uiState.update { it.copy(countryCode = code, authError = null) }
    }

    fun setPhoneDigits(digits: String) {
        val cleaned = digits.filter { it.isDigit() }.take(12)
        _uiState.update { it.copy(phoneDigits = cleaned, authError = null) }
    }

    fun requestOtp() {
        val state = _uiState.value
        if (!OtpManager.isValidPhoneDigits(state.phoneDigits)) {
            _uiState.update { it.copy(authError = "Enter a valid 7–12 digit phone number.") }
            return
        }
        val phoneE164 = OtpManager.normalizePhone(state.countryCode, state.phoneDigits)
        val challenge = OtpManager.createChallenge(phoneE164)
        _uiState.update {
            it.copy(
                authStep = AuthStep.OTP_VERIFY,
                otpChallenge = challenge,
                otpInput = "",
                otpSecondsLeft = (OtpManager.OTP_TTL_MILLIS / 1000L).toInt(),
                authError = null
            )
        }
        startOtpCountdown()
    }

    private fun startOtpCountdown() {
        otpTimerJob?.cancel()
        otpTimerJob = viewModelScope.launch {
            while (_uiState.value.otpSecondsLeft > 0) {
                delay(1_000L)
                _uiState.update { it.copy(otpSecondsLeft = (it.otpSecondsLeft - 1).coerceAtLeast(0)) }
            }
        }
    }

    fun setOtpInput(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(otpInput = digits, authError = null) }
    }

    fun fillDemoOtp() {
        val code = _uiState.value.otpChallenge?.previewCodeForDemo ?: return
        _uiState.update { it.copy(otpInput = code, authError = null) }
    }

    fun verifyOtp() {
        val challenge = _uiState.value.otpChallenge ?: return
        val entered = _uiState.value.otpInput
        if (entered.length != 6) {
            _uiState.update { it.copy(authError = "Please enter the 6-digit verification code.") }
            return
        }
        val (updatedChallenge, result) = OtpManager.verify(challenge, entered)
        when (result) {
            OtpVerifyResult.Success -> {
                otpTimerJob?.cancel()
                viewModelScope.launch {
                    val player = repository.signInWithVerifiedPhone(challenge.phoneE164)
                    _uiState.update {
                        it.copy(
                            authError = null,
                            onboardingName = player.displayName,
                            onboardingAvatarId = player.avatarId,
                            authStep = if (player.onboardingComplete) AuthStep.PHONE_ENTRY else AuthStep.ONBOARDING,
                            isAuthenticated = player.onboardingComplete
                        )
                    }
                    attachPlayerStreams(challenge.phoneE164, navigateToOnboardingIfNeeded = !player.onboardingComplete)
                }
            }
            OtpVerifyResult.Expired -> {
                _uiState.update {
                    it.copy(
                        otpChallenge = updatedChallenge,
                        authError = "Code expired. Tap Resend OTP to generate a new code."
                    )
                }
            }
            OtpVerifyResult.LockedOut -> {
                _uiState.update {
                    it.copy(
                        otpChallenge = updatedChallenge,
                        authError = "Too many attempts. Tap Resend OTP to try again."
                    )
                }
            }
            is OtpVerifyResult.InvalidCode -> {
                _uiState.update {
                    it.copy(
                        otpChallenge = updatedChallenge,
                        authError = "Incorrect code. ${result.attemptsLeft} attempt(s) left."
                    )
                }
            }
        }
    }

    fun backToPhoneEntry() {
        otpTimerJob?.cancel()
        _uiState.update {
            it.copy(
                authStep = AuthStep.PHONE_ENTRY,
                otpChallenge = null,
                otpInput = "",
                otpSecondsLeft = 0,
                authError = null
            )
        }
    }

    fun setOnboardingName(name: String) {
        _uiState.update { it.copy(onboardingName = name.take(18)) }
    }

    fun setOnboardingAvatar(avatarId: Int) {
        _uiState.update { it.copy(onboardingAvatarId = avatarId) }
    }

    fun finishOnboarding() {
        val phone = _uiState.value.player?.phoneE164 ?: return
        val name = _uiState.value.onboardingName
        val avatarId = _uiState.value.onboardingAvatarId
        viewModelScope.launch {
            repository.completeOnboarding(phone, name, avatarId)
            _uiState.update {
                it.copy(
                    isAuthenticated = true,
                    activeTab = NavTab.GAMES,
                    activeScreen = ActiveScreen.Lobby,
                    snackMessage = "Welcome to Royal Crest! 5,000 virtual chips ready."
                )
            }
        }
    }

    fun signOut() {
        playerJob?.cancel()
        ledgerJob?.cancel()
        missionJob?.cancel()
        tournamentJob?.cancel()
        otpTimerJob?.cancel()
        viewModelScope.launch {
            repository.signOut()
            _uiState.update {
                ClubUiState(
                    initializing = false,
                    isAuthenticated = false,
                    authStep = AuthStep.PHONE_ENTRY,
                    hapticsEnabled = it.hapticsEnabled
                )
            }
        }
    }

    // --- Navigation ---
    fun selectTab(tab: NavTab) {
        _uiState.update { it.copy(activeTab = tab, activeScreen = ActiveScreen.Lobby) }
    }

    fun openGame(gameType: GameType) {
        val screen = when (gameType) {
            GameType.AVIATOR_CRICKET -> ActiveScreen.AviatorCricket
            GameType.CHICKEN_ROAD -> ActiveScreen.ChickenRoad
            GameType.BLACKJACK -> ActiveScreen.Blackjack
            GameType.VIDEO_POKER -> ActiveScreen.VideoPoker
        }
        _uiState.update { it.copy(activeScreen = screen) }
    }

    fun closeGameToLobby() {
        _uiState.update { it.copy(activeScreen = ActiveScreen.Lobby) }
    }

    // --- Gameplay Economy Actions ---
    suspend fun placeVirtualBet(gameType: GameType, amount: Long): Boolean {
        val phone = _uiState.value.player?.phoneE164 ?: return false
        val ok = repository.deductBet(phone, amount, gameType)
        if (!ok) {
            _uiState.update {
                it.copy(snackMessage = "Not enough virtual chips. Claim a free refill in Rewards!")
            }
        }
        return ok
    }

    fun recordGameRound(
        gameType: GameType,
        betAmount: Long,
        payoutChips: Long,
        multiplier: Double,
        summaryTitle: String,
        crashPointForHistory: Double? = null
    ) {
        val phone = _uiState.value.player?.phoneE164 ?: return
        if (crashPointForHistory != null) {
            _uiState.update {
                it.copy(recentCricketMultipliers = (listOf(crashPointForHistory) + it.recentCricketMultipliers).take(10))
            }
        }
        viewModelScope.launch {
            repository.settleRound(
                phoneE164 = phone,
                gameType = gameType,
                betAmount = betAmount,
                payoutChips = payoutChips,
                multiplier = multiplier,
                summaryTitle = summaryTitle
            )
        }
    }

    // --- Rewards, Missions, Tournaments & Profile ---
    fun claimMission(missionId: String) {
        val phone = _uiState.value.player?.phoneE164 ?: return
        viewModelScope.launch {
            repository.claimMissionReward(phone, missionId)
                .onSuccess { chips ->
                    _uiState.update { it.copy(snackMessage = "+$chips virtual chips claimed!") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackMessage = err.message ?: "Unable to claim reward.") }
                }
        }
    }

    fun claimDailyCheckIn() {
        val phone = _uiState.value.player?.phoneE164 ?: return
        viewModelScope.launch {
            repository.claimDailyCheckIn(phone)
                .onSuccess { chips ->
                    _uiState.update { it.copy(snackMessage = "Daily check-in: +$chips virtual chips!") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackMessage = err.message ?: "Already claimed today.") }
                }
        }
    }

    fun claimFreeRefill() {
        val phone = _uiState.value.player?.phoneE164 ?: return
        viewModelScope.launch {
            repository.claimLowBalanceRefill(phone)
                .onSuccess { chips ->
                    _uiState.update { it.copy(snackMessage = "+$chips free practice chips added.") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackMessage = err.message ?: "Refill unavailable right now.") }
                }
        }
    }

    fun redeemBonusCode(code: String) {
        val phone = _uiState.value.player?.phoneE164 ?: return
        viewModelScope.launch {
            repository.redeemBonusCode(phone, code)
                .onSuccess { chips ->
                    _uiState.update { it.copy(snackMessage = "Code redeemed! +$chips virtual chips.") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackMessage = err.message ?: "Could not redeem code.") }
                }
        }
    }

    fun joinTournament(tournamentId: String) {
        val phone = _uiState.value.player?.phoneE164 ?: return
        viewModelScope.launch {
            repository.joinTournament(phone, tournamentId)
                .onSuccess {
                    _uiState.update { it.copy(snackMessage = "Joined tournament! Play the game to climb ranks.") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackMessage = err.message ?: "Unable to join tournament.") }
                }
        }
    }

    fun updateProfile(name: String, avatarId: Int) {
        val phone = _uiState.value.player?.phoneE164 ?: return
        viewModelScope.launch {
            repository.updateProfile(phone, name, avatarId)
            _uiState.update { it.copy(snackMessage = "Profile updated.") }
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackMessage = msg) }
    }

    fun clearSnackMessage() {
        _uiState.update { it.copy(snackMessage = null) }
    }

    class Factory(private val repository: ClubRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ClubViewModel(repository) as T
        }
    }
}
