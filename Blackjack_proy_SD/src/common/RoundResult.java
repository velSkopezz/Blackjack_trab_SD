package common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import common.Result;

public class RoundResult implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Outcome {
        BLACKJACK("3:2"), WIN("1:1"), PUSH("0:1"), LOSE("-1:1");	// compatible con el formato de almacenado

        private final String ratio;

        Outcome(String ratio) {
            this.ratio = ratio;
        }

        public String getRatio() {
            return ratio;
        }

        public int payout(int bet) {
            switch (this) {
                case BLACKJACK:
                    return bet * 3 / 2;
                case WIN:
                    return bet;
                case PUSH:
                    return 0;
                default:
                    return -bet;
            }
        }
    }

    private final Hand dealerHand;
    private final List<Result> results;

    public RoundResult(Hand dealerHand, List<Result> results) {
        this.dealerHand = new Hand(dealerHand);
        this.results = new ArrayList<>(results);
    }

    public Hand getDealerHand() {
        return dealerHand;
    }

    public List<Result> getEntries() {
        return Collections.unmodifiableList(results);
    }
}
