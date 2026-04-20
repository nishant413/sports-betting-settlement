package com.sporty.settlement.config;

import com.sporty.settlement.model.Bet;
import com.sporty.settlement.repository.BetRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner loadData(BetRepository repository) {
        return args -> {

            Bet bet1 = new Bet();
            bet1.setBetId("B1");
            bet1.setUserId("U1");
            bet1.setEventId("E1");
            bet1.setEventMarketId("M1");
            bet1.setEventWinnerId("T1");
            bet1.setBetAmount(100);
            bet1.setSettled(false);

            Bet bet2 = new Bet();
            bet2.setBetId("B2");
            bet2.setUserId("U2");
            bet2.setEventId("E1");
            bet2.setEventMarketId("M1");
            bet2.setEventWinnerId("T2");
            bet2.setBetAmount(200);
            bet2.setSettled(false);

            repository.save(bet1);
            repository.save(bet2);

            System.out.println("Dummy bets loaded");
        };
    }
}