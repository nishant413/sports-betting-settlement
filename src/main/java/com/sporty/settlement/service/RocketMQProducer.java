package com.sporty.settlement.service;

import com.sporty.settlement.model.BetSettlement;
import org.springframework.stereotype.Service;

@Service
public class RocketMQProducer {

    public void send(BetSettlement settlement) {
        System.out.println("Sending to RocketMQ: " + settlement);
    }
}