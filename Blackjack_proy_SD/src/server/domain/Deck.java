package server.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import common.Card;

/**
 * Una baraja de 52 cartas barajada. Si se acaba en mitad de una ronda se baraja otra.
 */
public class Deck {
    private final List<Card> cards = new ArrayList<>();

    public Deck() {
        refill();
    }

    private void refill() {
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
        Collections.shuffle(cards);
    }

    public Card deal() {
        if (cards.isEmpty()) {
            refill();
        }
        return cards.remove(cards.size() - 1);
    }
}
