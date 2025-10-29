package com.cribbage.ocr.domain

data class Player(
    val id: Int,
    val score: Int = 0,
    val hand: List<Card> = emptyList()
)

enum class GamePhase {
    SETUP,      // Game not started
    PEGGING,    // Playing cards and counting
    COUNTING,   // Counting hands
    GAME_OVER
}

data class GameState(
    val phase: GamePhase = GamePhase.SETUP,
    val players: List<Player> = listOf(Player(1), Player(2)),
    val playedCards: List<Pair<Int, Card>> = emptyList(), // Player ID and card
    val currentCount: Int = 0,
    val currentPlayerIndex: Int = 0,
    val dealer: Int = 1,
    val starter: Card? = null,
    val lastScoringAction: String? = null,
    val gameLog: List<String> = emptyList()
) {
    val currentPlayer: Player
        get() = players[currentPlayerIndex]

    val isGameOver: Boolean
        get() = players.any { it.score >= 121 }

    fun addCard(card: Card): GameState {
        val newCount = currentCount + card.countValue

        // If count would exceed 31, start new count
        if (newCount > 31) {
            return copy(
                playedCards = listOf(currentPlayerIndex to card),
                currentCount = card.countValue,
                gameLog = gameLog + "Go - new count started"
            )
        }

        val updatedPlayedCards = playedCards + (currentPlayerIndex to card)

        // Calculate points for this play
        val scoringResults = CribbageScorer.scorePlay(
            updatedPlayedCards.map { it.second },
            newCount
        )

        var updatedPlayers = players
        var actionMessage = "${currentPlayer.id} plays ${card}"

        if (scoringResults.isNotEmpty()) {
            val totalPoints = scoringResults.sumOf { it.points }
            updatedPlayers = players.toMutableList().apply {
                this[currentPlayerIndex] = currentPlayer.copy(
                    score = currentPlayer.score + totalPoints
                )
            }
            actionMessage += " - ${scoringResults.joinToString(", ") { it.reason }}"
        }

        // Check for "Go" (count at 31)
        if (newCount == 31) {
            return copy(
                players = updatedPlayers,
                playedCards = emptyList(),
                currentCount = 0,
                currentPlayerIndex = (currentPlayerIndex + 1) % players.size,
                lastScoringAction = actionMessage,
                gameLog = gameLog + actionMessage
            )
        }

        return copy(
            players = updatedPlayers,
            playedCards = updatedPlayedCards,
            currentCount = newCount,
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size,
            lastScoringAction = actionMessage,
            gameLog = gameLog + actionMessage
        )
    }

    fun resetCount(): GameState {
        return copy(
            playedCards = emptyList(),
            currentCount = 0,
            lastScoringAction = "Count reset - Go"
        )
    }

    fun reset(): GameState {
        return GameState()
    }
}
