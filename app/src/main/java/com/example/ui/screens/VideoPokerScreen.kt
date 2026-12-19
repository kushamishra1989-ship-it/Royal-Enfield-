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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameEngine
import com.example.data.GameType
import com.example.data.PlayingCard
import com.example.data.Rank
import com.example.data.Suit
import com.example.ui.components.BetChipSelector
import com.example.ui.components.GameTopBar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.PlayMoneyBanner
import com.example.ui.components.PlayingCardView
import com.example.ui.components.formatChips
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateCardSurface
import kotlinx.coroutines.launch

private enum class PokerPhase { IDLE, HOLD_PHASE, RESULT }

@Composable
fun VideoPokerScreen(
    chipsBalance: Long,
    hapticsEnabled: Boolean,
    onPlaceBet: suspend (GameType, Long) -> Boolean,
    onSettleRound: (GameType, Long, Long, Double, String, Double?) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var phase by remember { mutableStateOf(PokerPhase.IDLE) }
    var selectedBet by remember { mutableLongStateOf(100L) }
    var activeBet by remember { mutableLongStateOf(0L) }
    var deck by remember { mutableStateOf<MutableList<PlayingCard>>(mutableListOf()) }
    var hand by remember { mutableStateOf<List<PlayingCard>>(emptyList()) }
    var statusText by remember { mutableStateOf("Deal 5 cards • Jacks or Better pays!") }
    var winningHandName by remember { mutableStateOf<String?>(null) }
    var showPaytable by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        GameTopBar(
            title = "Video Poker",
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
            // Compact Live Paytable Strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SlateCardSurface,
                border = BorderStroke(1.dp, GoldHairline)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "JACKS OR BETTER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                        )
                        TextButton(
                            onClick = { showPaytable = true },
                            modifier = Modifier.testTag("poker_paytable_button")
                        ) {
                            Text("Full Paytable", color = RoyalGold, fontSize = 12.sp)
                        }
                    }
                    GameEngine.pokerPaytable.take(5).forEach { row ->
                        val isHit = winningHandName == row.handName
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isHit) EmeraldGlow.copy(alpha = 0.2f) else Color.Transparent,
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = row.handName,
                                fontSize = 12.sp,
                                color = if (isHit) EmeraldGlow else MutedSilver,
                                fontWeight = if (isHit) FontWeight.Bold else FontWeight.Normal
                            )
                            Text(
                                text = "${row.payoutMultiplier}x",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = if (isHit) EmeraldGlow else ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Velvet Poker Felt Stage
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, GoldHairline)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(EmeraldFelt, Color(0xFF07281D))
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (winningHandName != null) EmeraldGlow else IvoryText,
                                fontWeight = FontWeight.SemiBold
                            ),
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                        ) {
                            if (hand.isEmpty()) {
                                repeat(5) {
                                    PlayingCardView(
                                        card = PlayingCard(Suit.SPADES, Rank.ACE, faceUp = false),
                                        width = 58.dp,
                                        height = 88.dp
                                    )
                                }
                            } else {
                                hand.forEachIndexed { idx, card ->
                                    PlayingCardView(
                                        card = card,
                                        width = 58.dp,
                                        height = 88.dp,
                                        clickableHold = phase == PokerPhase.HOLD_PHASE,
                                        modifier = Modifier.testTag("poker_card_$idx"),
                                        onClick = {
                                            if (phase == PokerPhase.HOLD_PHASE) {
                                                hand = hand.mapIndexed { i, c ->
                                                    if (i == idx) c.copy(held = !c.held) else c
                                                }
                                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (phase == PokerPhase.HOLD_PHASE) "Tap any card to HOLD before drawing" else "Fair 52-card shuffle",
                            style = MaterialTheme.typography.labelSmall.copy(color = MutedSilver)
                        )
                    }
                }
            }

            BetChipSelector(
                selectedBet = selectedBet,
                enabled = phase != PokerPhase.HOLD_PHASE,
                onSelect = { selectedBet = it }
            )

            if (phase == PokerPhase.HOLD_PHASE) {
                GoldPrimaryButton(
                    text = "DRAW REPLACEMENTS",
                    onClick = {
                        val mutableDeck = deck.toMutableList()
                        val drawn = hand.map { card ->
                            if (card.held || mutableDeck.isEmpty()) card.copy(held = false)
                            else mutableDeck.removeAt(0)
                        }
                        deck = mutableDeck
                        hand = drawn
                        val eval = GameEngine.evaluatePokerHand(drawn)
                        val payout = activeBet * eval.payoutMultiplier
                        winningHandName = if (eval.payoutMultiplier > 0) eval.handName else null
                        statusText = if (payout > 0L) {
                            "${eval.handName}! +${formatChips(payout)} chips"
                        } else {
                            "${eval.handName} — No payout"
                        }
                        phase = PokerPhase.RESULT
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSettleRound(
                            GameType.VIDEO_POKER,
                            activeBet,
                            payout,
                            eval.payoutMultiplier.toDouble().coerceAtLeast(1.0),
                            if (payout > 0L) "Poker: ${eval.handName}" else "Poker Hand",
                            null
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    testTag = "poker_draw_button"
                )
            } else {
                GoldPrimaryButton(
                    text = "DEAL 5 CARDS  (${formatChips(selectedBet)} CHIPS)",
                    onClick = {
                        scope.launch {
                            val ok = onPlaceBet(GameType.VIDEO_POKER, selectedBet)
                            if (ok) {
                                activeBet = selectedBet
                                winningHandName = null
                                val freshDeck = GameEngine.createShuffledDeck()
                                val dealt = (0 until 5).map { freshDeck.removeAt(0) }
                                deck = freshDeck
                                hand = dealt
                                val preview = GameEngine.evaluatePokerHand(dealt)
                                statusText = if (preview.payoutMultiplier > 0)
                                    "Current: ${preview.handName}! Hold winners."
                                else
                                    "Select cards to HOLD, then Draw."
                                phase = PokerPhase.HOLD_PHASE
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    testTag = "poker_deal_button"
                )
            }

            PlayMoneyBanner()
            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showPaytable) {
        AlertDialog(
            onDismissRequest = { showPaytable = false },
            containerColor = SlateCardSurface,
            title = {
                Text("Jacks or Better Paytable", color = ChampagneGold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GameEngine.pokerPaytable.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(row.handName, color = IvoryText, fontSize = 14.sp)
                            Text(
                                "${row.payoutMultiplier}x",
                                fontFamily = JetBrainsMonoFamily,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                OutlinedButton(
                    onClick = { showPaytable = false },
                    border = BorderStroke(1.dp, RoyalGold)
                ) {
                    Text("Close", color = ChampagneGold)
                }
            }
        )
    }
}
