package com.sporty.settlement.kafka;

import com.sporty.settlement.model.EventOutcome;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private final KafkaTemplate<String, EventOutcome> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, EventOutcome> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(EventOutcome event) {
        kafkaTemplate.send("event-outcomes", event.getEventId(), event);
    }
}