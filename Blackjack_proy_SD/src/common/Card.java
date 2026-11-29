package common;

import java.io.Serializable;

/**
 * Carta de la baraja francesa, 
 */
public class Card implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Palo de la carta.
     */
    public enum Suit {
        HEARTS("H"), DIAMONDS("D"), CLUBS("C"), SPADES("S");

        private final String symbol;

        Suit(String symbol) {
            this.symbol = symbol;
        }

        public String getSymbol() {
            return symbol;
        }
    }

    /**
     * Valor de la carta de acuerdo con el Blackjack.
     */
    public enum Rank {
        TWO(2, "2"), THREE(3, "3"), FOUR(4, "4"), FIVE(5, "5"), SIX(6, "6"),
        SEVEN(7, "7"), EIGHT(8, "8"), NINE(9, "9"), TEN(10, "10"),
        JACK(10, "J"), QUEEN(10, "Q"), KING(10, "K"), ACE(11, "A");

        private final int value;
        private final String symbol;

        Rank(int value, String symbol) {
            this.value = value;
            this.symbol = symbol;
        }

        public int getValue() {
            return value;
        }

        public String getSymbol() {
            return symbol;
        }
    }

    private final Rank rank;
    private final Suit suit;

    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public Rank getRank() {
        return rank;
    }

    public Suit getSuit() {
        return suit;
    }

    @Override
    public String toString() {
        return rank.getSymbol() + suit.getSymbol();
    }
}
