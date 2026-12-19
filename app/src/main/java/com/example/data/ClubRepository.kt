package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlin.math.abs

private val Context.royalPrefs by preferencesDataStore(name = "royal_crest_prefs")

class ClubRepository(
    private val context: Context,
    private val db: AppDatabase
) {
    private val activePhoneKey = stringPreferencesKey("active_phone_e164")
    private val hapticsEnabledKey = booleanPreferencesKey("haptics_enabled")

    val activePhoneFlow: Flow<String?> = context.royalPrefs.data.map { it[activePhoneKey] }
    val hapticsEnabledFlow: Flow<Boolean> = context.royalPrefs.data.map { it[hapticsEnabledKey] ?: true }

    fun observePlayer(phone: String): Flow<PlayerEntity?> = db.playerDao().observePlayer(phone)
    fun observeLedger(phone: String): Flow<List<LedgerEntity>> = db.ledgerDao().observeLedger(phone)
    fun observeMissions(phone: String): Flow<List<MissionProgressEntity>> =
        db.missionDao().observeMissions(phone, currentEpochDay())
    fun observeTournamentScores(phone: String): Flow<List<TournamentScoreEntity>> =
        db.tournamentScoreDao().observeScores(phone)

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.royalPrefs.edit { it[hapticsEnabledKey] = enabled }
    }

    suspend fun signInWithVerifiedPhone(phoneE164: String): PlayerEntity {
        val existing = db.playerDao().getPlayer(phoneE164)
        val player = if (existing != null) {
            existing
        } else {
            val codeSuffix = abs(phoneE164.hashCode() % 9000 + 1000)
            val welcome = PlayerEntity(
                phoneE164 = phoneE164,
                displayName = "Player $codeSuffix",
                avatarId = 0,
                chipsBalance = 5_000L,
                vipXp = 0,
                roundsPlayed = 0,
                winsCount = 0,
                biggestWinChips = 0L,
                bestMultiplier = 1.0,
                referralCode = "RC-$codeSuffix",
                redeemedBonusCodesCsv = "",
                joinedTournamentIdsCsv = "",
                lastDailyCheckInEpochDay = -1L,
                checkInStreak = 0,
                onboardingComplete = false
            )
            db.playerDao().upsert(welcome)
            db.ledgerDao().insert(
                LedgerEntity(
                    phoneE164 = phoneE164,
                    title = "Welcome Virtual Chips",
                    gameTag = "BONUS",
                    deltaChips = 5_000L,
                    balanceAfter = 5_000L
                )
            )
            welcome
        }
        ensureTodayMissions(phoneE164)
        context.royalPrefs.edit { it[activePhoneKey] = phoneE164 }
        return player
    }

    suspend fun completeOnboarding(phoneE164: String, name: String, avatarId: Int) {
        val player = db.playerDao().getPlayer(phoneE164) ?: return
        val cleanName = name.trim().take(18).ifEmpty { player.displayName }
        db.playerDao().update(
            player.copy(
                displayName = cleanName,
                avatarId = avatarId,
                onboardingComplete = true
            )
        )
    }

    suspend fun updateProfile(phoneE164: String, name: String, avatarId: Int) {
        val player = db.playerDao().getPlayer(phoneE164) ?: return
        val cleanName = name.trim().take(18).ifEmpty { player.displayName }
        db.playerDao().update(player.copy(displayName = cleanName, avatarId = avatarId))
    }

    suspend fun signOut() {
        context.royalPrefs.edit { it.remove(activePhoneKey) }
    }

    suspend fun ensureTodayMissions(phoneE164: String) {
        val day = currentEpochDay()
        val existing = db.missionDao().getMissions(phoneE164, day)
        if (existing.isNotEmpty()) return
        val defaults = listOf(
            MissionProgressEntity(
                phoneE164 = phoneE164,
                missionId = "m1_aviator",
                epochDay = day,
                title = "Sky Striker",
                description = "Play 3 rounds of Aviator Cricket",
                currentValue = 0,
                targetValue = 3,
                rewardChips = 350L,
                claimed = false
            ),
            MissionProgressEntity(
                phoneE164 = phoneE164,
                missionId = "m2_chicken",
                epochDay = day,
                title = "Neon Crosser",
                description = "Complete 2 runs of Chicken Road",
                currentValue = 0,
                targetValue = 2,
                rewardChips = 350L,
                claimed = false
            ),
            MissionProgressEntity(
                phoneE164 = phoneE164,
                missionId = "m3_blackjack",
                epochDay = day,
                title = "Velvet Ace",
                description = "Win 2 hands of Blackjack 21",
                currentValue = 0,
                targetValue = 2,
                rewardChips = 400L,
                claimed = false
            ),
            MissionProgressEntity(
                phoneE164 = phoneE164,
                missionId = "m4_poker",
                epochDay = day,
                title = "Card Shark",
                description = "Play 2 hands of Video Poker",
                currentValue = 0,
                targetValue = 2,
                rewardChips = 300L,
                claimed = false
            )
        )
        db.missionDao().insertAll(defaults)
    }

    suspend fun deductBet(phoneE164: String, amount: Long, gameType: GameType): Boolean {
        if (amount <= 0L) return false
        val player = db.playerDao().getPlayer(phoneE164) ?: return false
        if (player.chipsBalance < amount) return false
        val newBalance = player.chipsBalance - amount
        db.playerDao().update(player.copy(chipsBalance = newBalance))
        db.ledgerDao().insert(
            LedgerEntity(
                phoneE164 = phoneE164,
                title = "${gameType.label} Play",
                gameTag = gameTag(gameType),
                deltaChips = -amount,
                balanceAfter = newBalance
            )
        )
        return true
    }

    suspend fun settleRound(
        phoneE164: String,
        gameType: GameType,
        betAmount: Long,
        payoutChips: Long,
        multiplier: Double,
        summaryTitle: String
    ) {
        val player = db.playerDao().getPlayer(phoneE164) ?: return
        val newBalance = player.chipsBalance + payoutChips
        val won = payoutChips > betAmount
        val netGain = (payoutChips - betAmount).coerceAtLeast(0L)
        val xpGain = (25 + (betAmount / 50L).toInt().coerceAtMost(75)) + if (won) 20 else 0

        val updatedPlayer = player.copy(
            chipsBalance = newBalance,
            vipXp = player.vipXp + xpGain,
            roundsPlayed = player.roundsPlayed + 1,
            winsCount = player.winsCount + if (won) 1 else 0,
            biggestWinChips = maxOf(player.biggestWinChips, netGain),
            bestMultiplier = maxOf(player.bestMultiplier, multiplier)
        )
        db.playerDao().update(updatedPlayer)

        if (payoutChips > 0L) {
            db.ledgerDao().insert(
                LedgerEntity(
                    phoneE164 = phoneE164,
                    title = summaryTitle,
                    gameTag = gameTag(gameType),
                    deltaChips = payoutChips,
                    balanceAfter = newBalance
                )
            )
        }

        // Update matching tournament score if player joined that arena
        if (netGain > 0L) {
            val joinedIds = splitCsv(player.joinedTournamentIdsCsv)
            val matchedTourney = tournamentCatalog.firstOrNull { it.gameType == gameType && it.id in joinedIds }
            if (matchedTourney != null) {
                val cur = db.tournamentScoreDao().getScore(phoneE164, matchedTourney.id)?.scoreChips ?: 0L
                db.tournamentScoreDao().upsert(
                    TournamentScoreEntity(
                        phoneE164 = phoneE164,
                        tournamentId = matchedTourney.id,
                        scoreChips = cur + netGain
                    )
                )
            }
        }

        // Auto-track daily missions
        ensureTodayMissions(phoneE164)
        val missions = db.missionDao().getMissions(phoneE164, currentEpochDay())
        missions.forEach { m ->
            val shouldAdvance = when (m.missionId) {
                "m1_aviator" -> gameType == GameType.AVIATOR_CRICKET
                "m2_chicken" -> gameType == GameType.CHICKEN_ROAD
                "m3_blackjack" -> gameType == GameType.BLACKJACK && won
                "m4_poker" -> gameType == GameType.VIDEO_POKER
                else -> false
            }
            if (shouldAdvance && m.currentValue < m.targetValue) {
                db.missionDao().update(m.copy(currentValue = (m.currentValue + 1).coerceAtMost(m.targetValue)))
            }
        }
    }

    suspend fun claimMissionReward(phoneE164: String, missionId: String): Result<Long> {
        val missions = db.missionDao().getMissions(phoneE164, currentEpochDay())
        val mission = missions.firstOrNull { it.missionId == missionId }
            ?: return Result.failure(IllegalStateException("Mission not found"))
        if (mission.claimed) return Result.failure(IllegalStateException("Already claimed"))
        if (mission.currentValue < mission.targetValue) {
            return Result.failure(IllegalStateException("Mission not completed yet"))
        }
        val player = db.playerDao().getPlayer(phoneE164)
            ?: return Result.failure(IllegalStateException("Player not found"))
        val newBalance = player.chipsBalance + mission.rewardChips
        db.missionDao().update(mission.copy(claimed = true))
        db.playerDao().update(player.copy(chipsBalance = newBalance, vipXp = player.vipXp + 40))
        db.ledgerDao().insert(
            LedgerEntity(
                phoneE164 = phoneE164,
                title = "Mission: ${mission.title}",
                gameTag = "MISSION",
                deltaChips = mission.rewardChips,
                balanceAfter = newBalance
            )
        )
        return Result.success(mission.rewardChips)
    }

    suspend fun claimDailyCheckIn(phoneE164: String): Result<Long> {
        val player = db.playerDao().getPlayer(phoneE164)
            ?: return Result.failure(IllegalStateException("Player not found"))
        val today = currentEpochDay()
        if (player.lastDailyCheckInEpochDay == today) {
            return Result.failure(IllegalStateException("Daily bonus already claimed today"))
        }
        val streak = if (player.lastDailyCheckInEpochDay == today - 1L) player.checkInStreak + 1 else 1
        val tier = VipTier.forXp(player.vipXp)
        val bonus = tier.dailyBonusChips + (streak.coerceAtMost(7) - 1) * 75L
        val newBalance = player.chipsBalance + bonus
        db.playerDao().update(
            player.copy(
                chipsBalance = newBalance,
                lastDailyCheckInEpochDay = today,
                checkInStreak = streak,
                vipXp = player.vipXp + 60
            )
        )
        db.ledgerDao().insert(
            LedgerEntity(
                phoneE164 = phoneE164,
                title = "Daily Check-In (Day $streak)",
                gameTag = "DAILY",
                deltaChips = bonus,
                balanceAfter = newBalance
            )
        )
        return Result.success(bonus)
    }

    suspend fun claimLowBalanceRefill(phoneE164: String): Result<Long> {
        val player = db.playerDao().getPlayer(phoneE164)
            ?: return Result.failure(IllegalStateException("Player not found"))
        if (player.chipsBalance >= 500L) {
            return Result.failure(IllegalStateException("Free refill available when below 500 chips"))
        }
        val refill = 1_500L
        val newBalance = player.chipsBalance + refill
        db.playerDao().update(player.copy(chipsBalance = newBalance))
        db.ledgerDao().insert(
            LedgerEntity(
                phoneE164 = phoneE164,
                title = "Free Practice Refill",
                gameTag = "REFILL",
                deltaChips = refill,
                balanceAfter = newBalance
            )
        )
        return Result.success(refill)
    }

    suspend fun redeemBonusCode(phoneE164: String, rawCode: String): Result<Long> {
        val code = rawCode.trim().uppercase()
        val grant = promoCatalog[code]
            ?: return Result.failure(IllegalArgumentException("Invalid code. Try ROYAL500, CRICKET250, or CLUB300"))
        val player = db.playerDao().getPlayer(phoneE164)
            ?: return Result.failure(IllegalStateException("Player not found"))
        val redeemed = splitCsv(player.redeemedBonusCodesCsv).toMutableSet()
        if (code in redeemed) {
            return Result.failure(IllegalStateException("Code $code already redeemed"))
        }
        redeemed.add(code)
        val newBalance = player.chipsBalance + grant
        db.playerDao().update(
            player.copy(
                chipsBalance = newBalance,
                redeemedBonusCodesCsv = redeemed.joinToString(",")
            )
        )
        db.ledgerDao().insert(
            LedgerEntity(
                phoneE164 = phoneE164,
                title = "Bonus Code: $code",
                gameTag = "CODE",
                deltaChips = grant,
                balanceAfter = newBalance
            )
        )
        return Result.success(grant)
    }

    suspend fun joinTournament(phoneE164: String, tournamentId: String): Result<Unit> {
        val info = tournamentCatalog.firstOrNull { it.id == tournamentId }
            ?: return Result.failure(IllegalArgumentException("Tournament not found"))
        val player = db.playerDao().getPlayer(phoneE164)
            ?: return Result.failure(IllegalStateException("Player not found"))
        val joined = splitCsv(player.joinedTournamentIdsCsv).toMutableSet()
        if (tournamentId in joined) return Result.success(Unit)
        if (player.chipsBalance < info.entryFeeChips) {
            return Result.failure(IllegalStateException("Need ${info.entryFeeChips} virtual chips to enter"))
        }
        joined.add(tournamentId)
        val newBalance = player.chipsBalance - info.entryFeeChips
        db.playerDao().update(
            player.copy(
                chipsBalance = newBalance,
                joinedTournamentIdsCsv = joined.joinToString(",")
            )
        )
        db.tournamentScoreDao().upsert(
            TournamentScoreEntity(
                phoneE164 = phoneE164,
                tournamentId = tournamentId,
                scoreChips = 0L
            )
        )
        if (info.entryFeeChips > 0L) {
            db.ledgerDao().insert(
                LedgerEntity(
                    phoneE164 = phoneE164,
                    title = "Arena Entry: ${info.title}",
                    gameTag = "ARENA",
                    deltaChips = -info.entryFeeChips,
                    balanceAfter = newBalance
                )
            )
        }
        return Result.success(Unit)
    }

    fun buildTournamentUiList(player: PlayerEntity, scores: List<TournamentScoreEntity>): List<TournamentUi> {
        val joinedIds = splitCsv(player.joinedTournamentIdsCsv)
        val scoreMap = scores.associate { it.tournamentId to it.scoreChips }
        return tournamentCatalog.map { spec ->
            val joined = spec.id in joinedIds
            val myScore = scoreMap[spec.id] ?: 0L
            val combined = buildList {
                spec.botScores.forEach { (botName, botScore) ->
                    add(
                        LeaderboardRow(
                            rank = 0,
                            name = botName,
                            scoreChips = botScore,
                            isCurrentUser = false,
                            isBot = true
                        )
                    )
                }
                if (joined) {
                    add(
                        LeaderboardRow(
                            rank = 0,
                            name = "${player.displayName} (You)",
                            scoreChips = myScore,
                            isCurrentUser = true,
                            isBot = false
                        )
                    )
                }
            }.sortedByDescending { it.scoreChips }
                .mapIndexed { idx, row -> row.copy(rank = idx + 1) }

            TournamentUi(
                id = spec.id,
                title = spec.title,
                gameType = spec.gameType,
                prizePoolChips = spec.prizePoolChips,
                entryFeeChips = spec.entryFeeChips,
                timeLeftLabel = spec.timeLeftLabel,
                joined = joined,
                standings = combined
            )
        }
    }

    suspend fun getActivePhone(): String? = activePhoneFlow.first()

    companion object {
        private val promoCatalog = mapOf(
            "ROYAL500" to 500L,
            "CRICKET250" to 250L,
            "CLUB300" to 300L
        )

        fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

        private fun splitCsv(csv: String): Set<String> =
            csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

        private fun gameTag(gameType: GameType): String = when (gameType) {
            GameType.AVIATOR_CRICKET -> "CRICKET"
            GameType.CHICKEN_ROAD -> "ROAD"
            GameType.BLACKJACK -> "21"
            GameType.VIDEO_POKER -> "POKER"
        }

        private data class TournamentSpec(
            val id: String,
            val title: String,
            val gameType: GameType,
            val prizePoolChips: Long,
            val entryFeeChips: Long,
            val timeLeftLabel: String,
            val botScores: List<Pair<String, Long>>
        )

        private val tournamentCatalog = listOf(
            TournamentSpec(
                id = "t_cricket_grand",
                title = "Stadium Six Cup",
                gameType = GameType.AVIATOR_CRICKET,
                prizePoolChips = 25_000L,
                entryFeeChips = 0L,
                timeLeftLabel = "06h 42m",
                botScores = listOf(
                    "Rival_Viper" to 4_250L,
                    "Rival_Striker" to 2_890L,
                    "Rival_Astra" to 1_640L,
                    "Rival_Blaze" to 780L
                )
            ),
            TournamentSpec(
                id = "t_chicken_sprint",
                title = "Midnight Lane Sprint",
                gameType = GameType.CHICKEN_ROAD,
                prizePoolChips = 18_000L,
                entryFeeChips = 100L,
                timeLeftLabel = "11h 15m",
                botScores = listOf(
                    "Rival_Runner" to 3_100L,
                    "Rival_Dash" to 1_920L,
                    "Rival_Cluck" to 1_150L,
                    "Rival_Nova" to 520L
                )
            ),
            TournamentSpec(
                id = "t_velvet_cards",
                title = "Velvet Felt Open",
                gameType = GameType.BLACKJACK,
                prizePoolChips = 30_000L,
                entryFeeChips = 250L,
                timeLeftLabel = "19h 08m",
                botScores = listOf(
                    "Rival_Ace" to 5_400L,
                    "Rival_Monarch" to 3_320L,
                    "Rival_Queen" to 2_180L,
                    "Rival_DealerX" to 960L
                )
            )
        )
    }
}
