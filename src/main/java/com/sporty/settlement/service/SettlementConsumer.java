package com.sporty.settlement.service;

import com.sporty.settlement.model.BetSettlement;
import com.sporty.settlement.repository.BetRepository;
import org.springframework.stereotype.Service;

@Service
public class SettlementConsumer {

    private final BetRepository repository;

    public SettlementConsumer(BetRepository repository) {
        this.repository = repository;
    }

    public void consume(BetSettlement settlement) {
        repository.findById(settlement.getBetId()).ifPresent(bet -> {
            bet.setSettled(true);
            repository.save(bet);
        });
    }
}