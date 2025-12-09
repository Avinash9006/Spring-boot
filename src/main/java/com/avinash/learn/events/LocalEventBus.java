package com.avinash.learn.events;

import org.springframework.stereotype.Component;

@Component("localEventBus")
public class LocalEventBus implements EventBus {
    @Override
    public void publishCustomerCreated(String payload) {
        // simple in-memory publish - in real world use ApplicationEventPublisher or Reactor
        System.out.println("[LocalEventBus] published: " + payload);
    }
}

