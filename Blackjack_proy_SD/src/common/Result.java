package common;

import java.io.Serializable;

import common.RoundResult.Outcome;

public class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String playerName;
    private final Outcome outcome;
    private final int amount;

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