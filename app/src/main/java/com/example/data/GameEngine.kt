package com.example.data

import java.security.SecureRandom
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Transparent, fair RNG game engine for free-to-play virtual-chip games.
 * All outcomes are strictly randomized per round with zero outcome rigging.
 */
object GameEngine {
    private val random = SecureRandom()

    /**
     * Generates a fair crash multiplier for Aviator Cricket.
     * Standard inverse-CDF curve with ~4% house variance capped at 50x.
     */
    fun generateCrashMultiplier(): Double {
        val u = random.nextDouble().coerceIn(0.0001, 0.9999)
        if (u < 0.04) return 1.00
        val raw = 0.96 / (1.0 - u)
        val clamped = min(50.0, max(1.02, raw))
        return floor(clamped * 100.0) / 100.0
    }

    /**
     * Generates fair lane survival outcomes for Chicken Road.
     * Each lane independently rolls against the selected difficulty's hazard probability.
     */
    fun generateChickenLaneHazards(difficulty: ChickenDifficulty): List<Boolean> {
        return difficulty.multipliers.map {
            random.nextDouble() < difficulty.hazardProbability
        }
    }

    fun createShuffledDeck(): MutableList<PlayingCard> {
        val deck = mutableListOf<PlayingCard>()
        for (suit in Suit.entries) {
            for (rank in Rank.entries) {
                deck.add(PlayingCard(suit = suit, rank = rank, faceUp = true))
            }
        }
        for (i in deck.lastIndex downTo 1) {
            val j = random.nextInt(i + 1)
            val tmp = deck[i]
            deck[i] = deck[j]
            deck[j] = tmp
        }
        return deck
    }

    fun blackjackValue(hand: List<PlayingCard>): Int {
        var total = 0
        var aces = 0
        for (card in hand) {
            total += card.rank.blackjackValue
            if (card.rank == Rank.ACE) aces++
        }
        while (total > 21 && aces > 0) {
            total -= 10
            aces--
        }
        return total
    }

    fun isBlackjack(hand: List<PlayingCard>): Boolean =
        hand.size == 2 && blackjackValue(hand) == 21

    val pokerPaytable: List<PokerEvalResult> = listOf(
        PokerEvalResult("Royal Flush", 250),
        PokerEvalResult("Straight Flush", 50),
        PokerEvalResult("Four of a Kind", 25),
        PokerEvalResult("Full House", 9),
        PokerEvalResult("Flush", 6),
        PokerEvalResult("Straight", 4),
        PokerEvalResult("Three of a Kind", 3),
        PokerEvalResult("Two Pair", 2),
        PokerEvalResult("Jacks or Better", 1)
    )

    fun evaluatePokerHand(cards: List<PlayingCard>): PokerEvalResult {
        if (cards.size != 5) return PokerEvalResult("No Win", 0)
        val ranks = cards.map { it.rank.value }.sorted()
        val suits = cards.map { it.suit }.toSet()
        val isFlush = suits.size == 1
        val freq = ranks.groupingBy { it }.eachCount().values.sortedDescending()

        val isWheel = ranks == listOf(2, 3, 4, 5, 14)
        val isSequential = ranks.zipWithNext().all { (a, b) -> b - a == 1 }
        val isStraight = isSequential || isWheel
        val isRoyal = isFlush && ranks == listOf(10, 11, 12, 13, 14)

        return when {
            isRoyal -> PokerEvalResult("Royal Flush", 250)
            isFlush && isStraight -> PokerEvalResult("Straight Flush", 50)
            freq == listOf(4, 1) -> PokerEvalResult("Four of a Kind", 25)
            freq == listOf(3, 2) -> PokerEvalResult("Full House", 9)
            isFlush -> PokerEvalResult("Flush", 6)
            isStraight -> PokerEvalResult("Straight", 4)
            freq == listOf(3, 1, 1) -> PokerEvalResult("Three of a Kind", 3)
            freq == listOf(2, 2, 1) -> PokerEvalResult("Two Pair", 2)
            freq == listOf(2, 1, 1, 1) -> {
                val pairRank = ranks.groupingBy { it }.eachCount().entries.first { it.value == 2 }.key
                if (pairRank >= 11) PokerEvalResult("Jacks or Better", 1)
                else PokerEvalResult("Low Pair", 0)
            }
            else -> PokerEvalResult("High Card", 0)
        }
    }
}
