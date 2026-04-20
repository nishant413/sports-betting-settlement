package com.sporty.settlement.kafka;
import com.sporty.settlement.model.EventOutcome;
import com.sporty.settlement.service.SettlementService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private final SettlementService settlementService;

    public KafkaConsumerService(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @KafkaListener(topics = "event-outcomes")
    public void consume(EventOutcome event) {
        settlementService.process(event);
    }
}