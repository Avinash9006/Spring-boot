package com.avinash.learn.mapper;

import org.mapstruct.*;

import com.avinash.learn.domain.Customer;
import com.avinash.learn.dto.CustomerRequest;
import com.avinash.learn.dto.CustomerResponse;


@Mapper(componentModel = "spring")
public interface CustomerMapper {
    Customer toEntity(CustomerRequest req);
    CustomerResponse toResponse(Customer entity);
}
