package com.avinash.learn.events.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CustomerEventsConsumer {

    @KafkaListener(topics = "${app.events.topic}", groupId = "customer-sync-group")
    public void listen(String message) {
        System.out.println("[KafkaConsumer] received: " + message);
        // TODO: idempotency, error handling, DLQ logic
    }
}
