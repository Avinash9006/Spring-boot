package com.avinash.learn.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.avinash.learn.domain.Customer;
import com.avinash.learn.dto.CustomerRequest;
import com.avinash.learn.dto.CustomerResponse;
import com.avinash.learn.events.EventBus;
import com.avinash.learn.events.kafka.CustomerEventsProducer;
import com.avinash.learn.mapper.CustomerMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import com.avinash.learn.repository.CustomerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerMapper mapper;
    private final EventBus localBus;
    private final CustomerEventsProducer kafkaProducer;
    private final ObjectMapper json = new ObjectMapper();

    public CustomerService(CustomerRepository repository,
                           @Qualifier("customerMapperImpl") CustomerMapper mapper,
                           EventBus localBus,
                           CustomerEventsProducer kafkaProducer) {
        this.repository = repository;
        this.mapper = mapper;
        this.localBus = localBus;
        this.kafkaProducer = kafkaProducer;
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest req) {
        // idempotency: if email exists return existing
        var existing = repository.findByEmail(req.getEmail());
        if (existing.isPresent()) {
            return mapper.toResponse(existing.get());
        }

        Customer customer = mapper.toEntity(req);
        @SuppressWarnings("null")
        Customer saved = repository.save(customer);

        // event payload
        try {
            String payload = json.writeValueAsString(mapper.toResponse(saved));
            // publish to in-memory event bus
            localBus.publishCustomerCreated(payload);
            // publish to kafka
            kafkaProducer.publish(payload);
        } catch (Exception e) {
            // log but do not fail the main transaction in this demo
            e.printStackTrace();
        }

        return mapper.toResponse(saved);
    }

    @SuppressWarnings("null")
    public CustomerResponse getById(Long id){
        return repository.findById(id)
                .map(mapper::toResponse)
                .orElse(null);
    }

    public List<CustomerResponse> listAll(){
        return repository.findAll().stream().map(mapper::toResponse).collect(Collectors.toList());
    }
}

