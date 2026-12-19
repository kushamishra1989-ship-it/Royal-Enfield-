package com.example.data

import androidx.compose.ui.graphics.Color

enum class VipTier(
    val title: String,
    val minXp: Int,
    val dailyBonusChips: Long,
    val badgeColorHex: Long,
    val perkSummary: String
) {
    BRONZE("Bronze", 0, 500, 0xFFCD7F32, "500 daily free chips & Arena access"),
    SILVER("Silver", 400, 800, 0xFFB8C4D4, "800 daily free chips & Silver Crest frame"),
    GOLD("Gold", 1200, 1250, 0xFFE6B64B, "1,250 daily free chips & priority tourney seat"),
    PLATINUM("Platinum", 2800, 2000, 0xFF67D4EF, "2,000 daily free chips & Platinum avatar aura"),
    DIAMOND("Royal Diamond", 6000, 3500, 0xFFB388FF, "3,500 daily free chips & Sovereign badge");

    val badgeColor: Color get() = Color(badgeColorHex)

    companion object {
        fun forXp(xp: Int): VipTier = entries.lastOrNull { xp >= it.minXp } ?: BRONZE

        fun nextTier(current: VipTier): VipTier? {
            val idx = entries.indexOf(current)
            return if (idx in 0 until entries.lastIndex) entries[idx + 1] else null
        }
    }
}

enum class GameType(val label: String, val subtitle: String, val maxMultiplierLabel: String) {
    AVIATOR_CRICKET("Aviator Cricket", "Ride the golden six before it drops", "Up to 50x"),
    CHICKEN_ROAD("Chicken Road", "Hop traffic lanes & cash out clean", "Up to 28x"),
    BLACKJACK("Blackjack 21", "Classic 52-card fair dealer table", "3:2 BJ"),
    VIDEO_POKER("Video Poker", "Jacks or Better • Hold & Draw", "Up to 250x")
}

enum class ChickenDifficulty(
    val label: String,
    val hazardProbability: Double,
    val multipliers: List<Double>
) {
    EASY(
        label = "Easy",
        hazardProbability = 0.18,
        multipliers = listOf(1.18, 1.42, 1.72, 2.08, 2.52, 3.08, 3.80, 4.75)
    ),
    MEDIUM(
        label = "Medium",
        hazardProbability = 0.28,
        multipliers = listOf(1.32, 1.76, 2.38, 3.25, 4.50, 6.25, 8.80, 12.60)
    ),
    HARD(
        label = "Hard",
        hazardProbability = 0.39,
        multipliers = listOf(1.55, 2.45, 3.90, 6.30, 10.20, 16.50, 22.00, 28.00)
    )
}

enum class NavTab(val label: String) {
    GAMES("Games"),
    ARENA("Arena"),
    REWARDS("Rewards"),
    PROFILE("Profile")
}

sealed class ActiveScreen {
    data object Lobby : ActiveScreen()
    data object AviatorCricket : ActiveScreen()
    data object ChickenRoad : ActiveScreen()
    data object Blackjack : ActiveScreen()
    data object VideoPoker : ActiveScreen()
}

enum class AvatarStyle(
    val id: Int,
    val label: String,
    val monogram: String,
    val bgColorHex: Long,
    val ringColorHex: Long
) {
    CROWN(0, "Monarch", "RC", 0xFF1D2A3A, 0xFFE6B64B),
    ACE(1, "Spade Ace", "A♠", 0xFF0E3427, 0xFF2AD67A),
    STRIKER(2, "Six Hitter", "XI", 0xFF3A161F, 0xFFF2646D),
    PHOENIX(3, "Road Runner", "RR", 0xFF2A1D42, 0xFFB388FF),
    COMET(4, "High Roller", "VIP", 0xFF12283F, 0xFF4B90FF),
    DIAMOND(5, "Royal Gem", "♦", 0xFF2E2614, 0xFFF6DC8B);

    companion object {
        fun byId(id: Int): AvatarStyle = entries.firstOrNull { it.id == id } ?: CROWN
    }
}

enum class Suit(val symbol: String, val isRed: Boolean) {
    SPADES("♠", false),
    HEARTS("♥", true),
    DIAMONDS("♦", true),
    CLUBS("♣", false)
}

enum class Rank(val label: String, val value: Int, val blackjackValue: Int) {
    TWO("2", 2, 2),
    THREE("3", 3, 3),
    FOUR("4", 4, 4),
    FIVE("5", 5, 5),
    SIX("6", 6, 6),
    SEVEN("7", 7, 7),
    EIGHT("8", 8, 8),
    NINE("9", 9, 9),
    TEN("10", 10, 10),
    JACK("J", 11, 10),
    QUEEN("Q", 12, 10),
    KING("K", 13, 10),
    ACE("A", 14, 11)
}

data class PlayingCard(
    val suit: Suit,
    val rank: Rank,
    val faceUp: Boolean = true,
    val held: Boolean = false
)

data class PokerEvalResult(
    val handName: String,
    val payoutMultiplier: Int
)

data class LeaderboardRow(
    val rank: Int,
    val name: String,
    val scoreChips: Long,
    val isCurrentUser: Boolean,
    val isBot: Boolean
)

data class TournamentUi(
    val id: String,
    val title: String,
    val gameType: GameType,
    val prizePoolChips: Long,
    val entryFeeChips: Long,
    val timeLeftLabel: String,
    val joined: Boolean,
    val standings: List<LeaderboardRow>
)
