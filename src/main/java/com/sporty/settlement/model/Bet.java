package com.sporty.settlement.model;
import lombok.Data;

@Data
public class Bet {
    private String betId;
    private String userId;
    private String eventId;
    private String eventMarketId;
    private String eventWinnerId;
    private double betAmount;
    private boolean settled;
}
