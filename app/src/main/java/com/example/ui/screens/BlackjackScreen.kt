package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameEngine
import com.example.data.GameType
import com.example.data.PlayingCard
import com.example.ui.components.BetChipSelector
import com.example.ui.components.GameTopBar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.PlayMoneyBanner
import com.example.ui.components.PlayingCardView
import com.example.ui.components.formatChips
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.InkOnGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalGold
import kotlinx.coroutines.launch

private enum class BjPhase { BETTING, PLAYER_TURN, FINISHED }

@Composable
fun BlackjackScreen(
    chipsBalance: Long,
    hapticsEnabled: Boolean,
    onPlaceBet: suspend (GameType, Long) -> Boolean,
    onSettleRound: (GameType, Long, Long, Double, String, Double?) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var phase by remember { mutableStateOf(BjPhase.BETTING) }
    var selectedBet by remember { mutableLongStateOf(100L) }
    var activeBet by remember { mutableLongStateOf(0L) }
    var deck by remember { mutableStateOf<MutableList<PlayingCard>>(mutableListOf()) }
    var playerHand by remember { mutableStateOf<List<PlayingCard>>(emptyList()) }
    var dealerHand by remember { mutableStateOf<List<PlayingCard>>(emptyList()) }
    var resultText by remember { mutableStateOf("Place virtual chips and tap DEAL.") }
    var resultColor by remember { mutableStateOf(MutedSilver) }

    fun finishHand(finalDealer: List<PlayingCard>, currentPlayer: List<PlayingCard>, wager: Long) {
        val revealedDealer = finalDealer.map { it.copy(faceUp = true) }
        dealerHand = revealedDealer
        val pVal = GameEngine.blackjackValue(currentPlayer)
        val dVal = GameEngine.blackjackValue(revealedDealer)
        val pBj = GameEngine.isBlackjack(currentPlayer)
        val dBj = GameEngine.isBlackjack(revealedDealer)

        val (payout, mult, message, color) = when {
            pVal > 21 -> Quad(0L, 1.0, "Bust ($pVal). Dealer wins.", CrimsonAccent)
            pBj && !dBj -> Quad((wager * 2.5).toLong(), 2.5, "BLACKJACK 3:2! +${formatChips((wager * 2.5).toLong())} chips!", ChampagneGold)
            dBj && !pBj -> Quad(0L, 1.0, "Dealer has Blackjack.", CrimsonAccent)
            dVal > 21 -> Quad(wager * 2, 2.0, "Dealer busts ($dVal)! You win +${formatChips(wager * 2)}!", EmeraldGlow)
            pVal > dVal -> Quad(wager * 2, 2.0, "You win ($pVal vs $dVal)! +${formatChips(wager * 2)}", EmeraldGlow)
            pVal == dVal -> Quad(wager, 1.0, "Push ($pVal). Bet returned.", ChampagneGold)
            else -> Quad(0L, 1.0, "Dealer wins ($dVal vs $pVal).", CrimsonAccent)
        }
        phase = BjPhase.FINISHED
        resultText = message
        resultColor = color
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onSettleRound(GameType.BLACKJACK, wager, payout, mult, if (payout > wager) "Blackjack Win" else if (payout == wager) "Blackjack Push" else "Blackjack Round", null)
    }

    fun dealerDrawAndSettle(wager: Long, currentPlayer: List<PlayingCard>) {
        val mutableDeck = deck.toMutableList()
        val dHand = dealerHand.map { it.copy(faceUp = true) }.toMutableList()
        while (GameEngine.blackjackValue(dHand) < 17 && mutableDeck.isNotEmpty()) {
            dHand.add(mutableDeck.removeAt(0))
        }
        deck = mutableDeck
        finishHand(dHand, currentPlayer, wager)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        GameTopBar(
            title = "Blackjack 21",
            chipsBalance = chipsBalance,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Emerald Velvet Felt Table
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(370.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(2.dp, GoldHairline),
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(EmeraldFelt, Color(0xFF07291E), Color(0xFF041A13))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Dealer Zone
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val dealerShownScore = if (dealerHand.any { !it.faceUp }) {
                                dealerHand.firstOrNull()?.rank?.blackjackValue?.toString() ?: "0"
                            } else if (dealerHand.isNotEmpty()) {
                                GameEngine.blackjackValue(dealerHand).toString()
                            } else "-"
                            Text(
                                text = "DEALER  •  $dealerShownScore",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ChampagneGold,
                                    letterSpacing = 1.6.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
                                if (dealerHand.isEmpty()) {
                                    repeat(2) {
                                        PlayingCardView(
                                            card = PlayingCard(
                                                suit = com.example.data.Suit.SPADES,
                                                rank = com.example.data.Rank.ACE,
                                                faceUp = false
                                            )
                                        )
                                    }
                                } else {
                                    dealerHand.forEach { card -> PlayingCardView(card = card) }
                                }
                            }
                        }

                        // Table Status Pill
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ObsidianBg.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, GoldHairline)
                        ) {
                            Text(
                                text = resultText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = resultColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }

                        // Player Zone
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(horizontalArrangement = Arrangement.spacedBy((-12).dp)) {
                                if (playerHand.isEmpty()) {
                                    repeat(2) {
                                        PlayingCardView(
                                            card = PlayingCard(
                                                suit = com.example.data.Suit.HEARTS,
                                                rank = com.example.data.Rank.KING,
                                                faceUp = false
                                            )
                                        )
                                    }
                                } else {
                                    playerHand.forEach { card -> PlayingCardView(card = card) }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            val pScore = if (playerHand.isNotEmpty()) GameEngine.blackjackValue(playerHand).toString() else "-"
                            Text(
                                text = "YOUR HAND  •  $pScore",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = IvoryText,
                                    letterSpacing = 1.6.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            BetChipSelector(
                selectedBet = selectedBet,
                enabled = phase != BjPhase.PLAYER_TURN,
                onSelect = { selectedBet = it }
            )

            if (phase == BjPhase.PLAYER_TURN) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (deck.isEmpty()) return@Button
                            val mutableDeck = deck.toMutableList()
                            val nextHand = playerHand + mutableDeck.removeAt(0)
                            deck = mutableDeck
                            playerHand = nextHand
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (GameEngine.blackjackValue(nextHand) > 21) {
                                finishHand(dealerHand, nextHand, activeBet)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("bj_hit_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldGlow,
                            contentColor = InkOnGold
                        )
                    ) {
                        Text("HIT", fontWeight = FontWeight.ExtraBold)
                    }
                    GoldPrimaryButton(
                        text = "STAND",
                        onClick = { dealerDrawAndSettle(activeBet, playerHand) },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        testTag = "bj_stand_button"
                    )
                    if (playerHand.size == 2 && chipsBalance >= activeBet) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val doubled = onPlaceBet(GameType.BLACKJACK, activeBet)
                                    if (doubled && deck.isNotEmpty()) {
                                        val totalWager = activeBet * 2
                                        activeBet = totalWager
                                        val mutableDeck = deck.toMutableList()
                                        val nextHand = playerHand + mutableDeck.removeAt(0)
                                        deck = mutableDeck
                                        playerHand = nextHand
                                        if (GameEngine.blackjackValue(nextHand) > 21) {
                                            finishHand(dealerHand, nextHand, totalWager)
                                        } else {
                                            dealerDrawAndSettle(totalWager, nextHand)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("bj_double_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, RoyalGold)
                        ) {
                            Text("2x", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = ChampagneGold)
                        }
                    }
                }
            } else {
                GoldPrimaryButton(
                    text = "DEAL CARDS  (${formatChips(selectedBet)} CHIPS)",
                    onClick = {
                        scope.launch {
                            val ok = onPlaceBet(GameType.BLACKJACK, selectedBet)
                            if (ok) {
                                activeBet = selectedBet
                                val newDeck = GameEngine.createShuffledDeck()
                                val p = listOf(newDeck.removeAt(0), newDeck.removeAt(0))
                                val d = listOf(newDeck.removeAt(0), newDeck.removeAt(0).copy(faceUp = false))
                                deck = newDeck
                                playerHand = p
                                dealerHand = d
                                if (GameEngine.isBlackjack(p) || GameEngine.isBlackjack(d.map { it.copy(faceUp = true) })) {
                                    finishHand(d, p, selectedBet)
                                } else {
                                    phase = BjPhase.PLAYER_TURN
                                    resultText = "Hit, Stand, or Double Down."
                                    resultColor = IvoryText
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    testTag = "bj_deal_button"
                )
            }

            PlayMoneyBanner()
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
