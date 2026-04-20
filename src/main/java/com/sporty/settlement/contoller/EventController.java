package com.sporty.settlement.contoller;
import com.sporty.settlement.kafka.KafkaProducerService;
import com.sporty.settlement.model.EventOutcome;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
public class EventController {

    private final KafkaProducerService producer;

    public EventController(KafkaProducerService producer) {
        this.producer = producer;
    }

    @PostMapping
    public String publish(@RequestBody EventOutcome event) {
        producer.send(event);
        return "Event sent to Kafka";
    }
}