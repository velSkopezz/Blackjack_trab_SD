package common;

import java.io.Serializable;

import common.RoundResult.Outcome;

/**
 * Almacena los datos de un resultado de una partida de un jugador.
 */
public class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String playerName;
    private final Outcome outcome;
    private final int amount;

    /**
     * Crea una instancia de resultado de una partida.
     * 
     * @param playerName	jugador al que afecta el resultado
     * @param outcome		tipo de multiplicador respecto a la cantidad del resultado
     * @param amount		cantidad asociada al resultado
     */
    public Result(String playerName, Outcome outcome, int amount) {
        this.playerName = playerName;
        this.outcome = outcome;
        this.amount = amount;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Outcome getOutcome() {
        return outcome;
    }

    public int getAmount() {
        return amount;
    }
}