package com.sporty.settlement.service;

import com.sporty.settlement.model.*;
import com.sporty.settlement.repository.BetRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SettlementService {

    private final BetRepository repository;
    private final RocketMQProducer rocketProducer;

    public SettlementService(BetRepository repository,
                             RocketMQProducer rocketProducer) {
        this.repository = repository;
        this.rocketProducer = rocketProducer;
    }

    public void process(EventOutcome event) {
        System.out.println("Processing event: " + event.getEventId());
        List<Bet> bets = repository.findByEventId(event.getEventId());
        System.out.println("Found " + bets.size() + " bets for event " + event.getEventId());

        for (Bet bet : bets) {

            System.out.println("Processing bet: " + bet.getBetId());

            if (bet.isSettled()) {
                System.out.println("Skipping already settled bet: " + bet.getBetId());
                continue;
            }

            boolean won = bet.getEventWinnerId()
                    .equals(event.getEventWinnerId());

            double payout = won ? bet.getBetAmount() * 2 : 0;

            System.out.println("Bet result -> won: " + won + ", payout: " + payout);

            BetSettlement settlement =
                    new BetSettlement(bet.getBetId(), won, payout);
            bet.setSettled(true);
            rocketProducer.send(settlement);
        }
    }
}