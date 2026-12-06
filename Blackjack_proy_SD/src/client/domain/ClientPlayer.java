package client.domain;

import common.Hand;
import common.Player;
import common.PlayerInfo;

/**
 * El jugador visto desde el cliente: solo guarda lo último que ha dicho el
 * servidor sobre él. Lo escribe el hilo lector y lo lee la interfaz.
 */
public class ClientPlayer implements Player {
    private volatile String name;
    private volatile int balance;
    private volatile int bet;
    private volatile Hand hand = new Hand();
    private volatile State state = State.WAITING;

    public ClientPlayer(String name) {
        this.name = name;
    }

    // Está pensado para actualizar información enviada desde el servidor
    /**
     * Obtiene y actualiza los datos obtenidos desde un PlayerInfo. 
     * 
     * @param info
     */
    public void update(PlayerInfo info) {
        this.name = info.getName();
        this.balance = info.getBalance();
        this.bet = info.getBet();
        this.hand = info.getHand();
        this.state = info.getState();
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
