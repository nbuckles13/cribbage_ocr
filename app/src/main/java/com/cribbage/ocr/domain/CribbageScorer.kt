package com.cribbage.ocr.domain

data class ScoringResult(
    val points: Int,
    val reason: String
)

object CribbageScorer {

    /**
     * Calculate points for "the play" (pegging phase)
     * Returns points and description of what scored
     */
    fun scorePlay(playedCards: List<Card>, currentCount: Int): List<ScoringResult> {
        if (playedCards.isEmpty()) return emptyList()

        val results = mutableListOf<ScoringResult>()

        // Check for 15
        if (currentCount == 15) {
            results.add(ScoringResult(2, "Fifteen for 2"))
        }

        // Check for 31
        if (currentCount == 31) {
            results.add(ScoringResult(2, "Thirty-one for 2"))
        }

        // Check for pairs, triple, and quadruple
        val pairPoints = checkPairs(playedCards)
        if (pairPoints > 0) {
            val description = when (pairPoints) {
                2 -> "Pair for 2"
                6 -> "Three of a kind for 6"
                12 -> "Four of a kind for 12"
                else -> "Pair for $pairPoints"
            }
            results.add(ScoringResult(pairPoints, description))
        }

        // Check for runs (sequence of 3+ cards)
        val runPoints = checkRuns(playedCards)
        if (runPoints > 0) {
            val runLength = runPoints
            results.add(ScoringResult(runPoints, "Run of $runLength for $runPoints"))
        }

        return results
    }

    /**
     * Calculate hand points (for counting phase)
     * Includes flush, pairs, fifteens, runs, and nobs
     */
    fun scoreHand(hand: List<Card>, starter: Card, isCrib: Boolean = false): List<ScoringResult> {
        val results = mutableListOf<ScoringResult>()
        val allCards = hand + starter

        // Fifteens - check all combinations
        val fifteens = countFifteens(allCards)
        if (fifteens > 0) {
            results.add(ScoringResult(fifteens * 2, "$fifteens fifteens for ${fifteens * 2}"))
        }

        // Pairs
        val pairs = countPairs(allCards)
        if (pairs > 0) {
            results.add(ScoringResult(pairs * 2, "$pairs pairs for ${pairs * 2}"))
        }

        // Runs
        val runs = findBestRuns(allCards)
        if (runs.isNotEmpty()) {
            val totalRunPoints = runs.sumOf { it.size }
            results.add(ScoringResult(totalRunPoints, "${runs.size} runs of ${runs[0].size} for $totalRunPoints"))
        }

        // Flush (4 cards same suit in hand, or 5 if starter matches)
        val flushPoints = checkFlush(hand, starter, isCrib)
        if (flushPoints > 0) {
            results.add(ScoringResult(flushPoints, "Flush for $flushPoints"))
        }

        // Nobs (Jack of same suit as starter)
        val nobsPoints = checkNobs(hand, starter)
        if (nobsPoints > 0) {
            results.add(ScoringResult(1, "Nobs for 1"))
        }

        return results
    }

    private fun checkPairs(cards: List<Card>): Int {
        if (cards.size < 2) return 0

        // Only check the most recent cards for consecutive pairs
        var pairCount = 0
        var i = cards.size - 1

        while (i > 0 && cards[i].rank == cards[i - 1].rank) {
            pairCount++
            i--
        }

        if (pairCount == 0) return 0

        // Convert consecutive matching cards to points
        // 2 cards = 1 pair = 2 points
        // 3 cards = 3 pairs = 6 points
        // 4 cards = 6 pairs = 12 points
        val matchingCards = pairCount + 1
        return when (matchingCards) {
            2 -> 2
            3 -> 6
            4 -> 12
            else -> 0
        }
    }

    private fun checkRuns(cards: List<Card>): Int {
        if (cards.size < 3) return 0

        // Check for runs starting from the most recent cards
        for (length in cards.size downTo 3) {
            val recentCards = cards.takeLast(length)
            if (isRun(recentCards)) {
                return length
            }
        }

        return 0
    }

    private fun isRun(cards: List<Card>): Boolean {
        if (cards.size < 3) return false

        val sorted = cards.sortedBy { it.rank.value }
        for (i in 1 until sorted.size) {
            if (sorted[i].rank.value != sorted[i - 1].rank.value + 1) {
                return false
            }
        }
        return true
    }

    private fun countFifteens(cards: List<Card>): Int {
        var count = 0
        val n = cards.size

        // Check all possible combinations
        for (mask in 1 until (1 shl n)) {
            var sum = 0
            for (i in 0 until n) {
                if ((mask and (1 shl i)) != 0) {
                    sum += cards[i].countValue
                }
            }
            if (sum == 15) count++
        }

        return count
    }

    private fun countPairs(cards: List<Card>): Int {
        var count = 0
        for (i in cards.indices) {
            for (j in i + 1 until cards.size) {
                if (cards[i].rank == cards[j].rank) {
                    count++
                }
            }
        }
        return count
    }

    private fun findBestRuns(cards: List<Card>): List<List<Card>> {
        // Find the longest run(s) in the hand
        for (length in cards.size downTo 3) {
            val runs = findRunsOfLength(cards, length)
            if (runs.isNotEmpty()) {
                return runs
            }
        }
        return emptyList()
    }

    private fun findRunsOfLength(cards: List<Card>, targetLength: Int): List<List<Card>> {
        val runs = mutableListOf<List<Card>>()
        val n = cards.size

        // Check all combinations of targetLength cards
        fun combinations(start: Int, current: List<Card>) {
            if (current.size == targetLength) {
                if (isRun(current)) {
                    runs.add(current)
                }
                return
            }

            for (i in start until n) {
                combinations(i + 1, current + cards[i])
            }
        }

        combinations(0, emptyList())
        return runs
    }

    private fun checkFlush(hand: List<Card>, starter: Card, isCrib: Boolean): Int {
        val handSuit = hand[0].suit
        val allHandSameSuit = hand.all { it.suit == handSuit }

        if (!allHandSameSuit) return 0

        // In crib, all 5 cards must be same suit
        if (isCrib) {
            return if (starter.suit == handSuit) 5 else 0
        }

        // In hand, 4 cards same suit = 4 points, or 5 if starter matches
        return if (starter.suit == handSuit) 5 else 4
    }

    private fun checkNobs(hand: List<Card>, starter: Card): Int {
        return if (hand.any { it.rank == Rank.JACK && it.suit == starter.suit }) 1 else 0
    }
}
