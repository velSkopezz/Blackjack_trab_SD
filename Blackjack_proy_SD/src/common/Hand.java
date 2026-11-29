package common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

/**
 * Mano de cartas.
 */
public class Hand implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Card> cards = new ArrayList<>();

    public Hand() {
    }

    
    public Hand(Hand other) {
        this.cards.addAll(other.getCards());
    }

    public void add(Card card) {
        cards.add(card);
    }

    public void clear() {
        cards.clear();
    }

    public List<Card> getCards() {
        return this.cards;
    }

    /**
     * Cuenta el valor de la mano. El valor de las figuras es de 10 y el del 
     * AS es de 11, salvo que la suma supere el 21. En cuyo caso, el AS vale 1.
     * 
     * @return valor de la mano
     */
    public int getValue() {
        int total = 0;
        int aces = 0;
        for (Card card : cards) {
            total += card.getRank().getValue();
            if (card.getRank() == Card.Rank.ACE) {
                aces++;
            }
        }
        while (total > 21 && aces > 0) {
            total -= 10;
            aces--;
        }
        return total;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && getValue() == 21;
    }

    public boolean isBust() {
        return getValue() > 21;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < cards.size(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(cards.get(i));
        }
        return sb.append("] (").append(getValue()).append(")").toString();
    }
}
