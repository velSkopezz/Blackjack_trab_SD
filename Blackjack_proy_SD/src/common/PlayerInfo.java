package common;

import java.io.Serializable;

/**
 * Información de jugador para serializar del servidor.
 */
public class PlayerInfo implements Player, Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final int balance;
    private final int bet;
    private final Hand hand;
    private final State state;

    public PlayerInfo(String name, int balance, int bet, Hand hand, State state) {
        this.name = name;
        this.balance = balance;
        this.bet = bet;
        this.hand = new Hand(hand);	// por si cambia
        this.state = state;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getBalance() {
        return balance;
    }

    public int getBet() {
        return bet;
    }

    @Override
    public Hand getHand() {
        return hand;
    }

    @Override
    public State getState() {
        return state;
    }
}
