package com.avinash.learn.api;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.avinash.learn.dto.CustomerRequest;
import com.avinash.learn.dto.CustomerResponse;
import com.avinash.learn.service.CustomerService;

import org.springframework.validation.annotation.Validated;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Validated @RequestBody CustomerRequest req){
        CustomerResponse created = service.createCustomer(req);
        URI location = URI.create("/api/v1/customers/" + created.getId());
        return ResponseEntity.created(location)
                             .body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> get(@PathVariable Long id){
        CustomerResponse res = service.getById(id);
        if (res == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(res);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> list(){
        return ResponseEntity.ok(service.listAll());
    }
}

