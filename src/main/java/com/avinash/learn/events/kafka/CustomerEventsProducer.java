package com.avinash.learn.events.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CustomerEventsProducer {

    private final KafkaTemplate<String,String> kafkaTemplate;
    private final String topic;

    public CustomerEventsProducer(KafkaTemplate<String,String> kafkaTemplate,
                                  @Value("${app.events.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(String payload) {
        kafkaTemplate.send(topic, payload);
    }
}
