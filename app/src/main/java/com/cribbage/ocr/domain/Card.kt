package com.cribbage.ocr.domain

enum class Suit {
    HEARTS, DIAMONDS, CLUBS, SPADES
}

enum class Rank(val value: Int, val countValue: Int) {
    ACE(1, 1),
    TWO(2, 2),
    THREE(3, 3),
    FOUR(4, 4),
    FIVE(5, 5),
    SIX(6, 6),
    SEVEN(7, 7),
    EIGHT(8, 8),
    NINE(9, 9),
    TEN(10, 10),
    JACK(11, 10),
    QUEEN(12, 10),
    KING(13, 10);

    val displayName: String
        get() = when (this) {
            ACE -> "A"
            JACK -> "J"
            QUEEN -> "Q"
            KING -> "K"
            else -> value.toString()
        }
}

data class Card(
    val rank: Rank,
    val suit: Suit
) {
    val countValue: Int get() = rank.countValue

    override fun toString(): String = "${rank.displayName}${suit.name[0]}"
}
