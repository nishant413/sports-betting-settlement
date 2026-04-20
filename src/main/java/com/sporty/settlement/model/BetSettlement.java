package com.sporty.settlement.model;

import lombok.Data;

@Data
public class BetSettlement {
    private String betId;
    private boolean won;
    private double payoutAmount;

    public BetSettlement() {}

    public BetSettlement(String betId, boolean won, double payoutAmount) {
        this.betId = betId;
        this.won = won;
        this.payoutAmount = payoutAmount;
    }

}
