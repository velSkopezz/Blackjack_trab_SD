package common;

/**
 * Información generalizada que debe presentar un Player. Orientada a ser Serializable. 
 */
public interface Player {
    enum State {	// revisar si declarar un enum en interface
        WAITING,
        BETTING,   // implica que puede apostar
        PLAYING,
        STANDING,
        BUST,
        BLACKJACK
    }

    String getName();

    int getBalance();

    Hand getHand();

    State getState();
}
