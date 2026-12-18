package com.lokesh.customermanagement.customer;

import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerEntity toEntity(CreateCustomerRequest request) {
        return new CustomerEntity(
                request.name(),
                request.email(),
                request.phone()
        );
    }

    public void updateEntity(CustomerEntity entity, UpdateCustomerRequest request) {
        entity.setName(request.name());
        entity.setEmail(request.email());
        entity.setPhone(request.phone());
    }

    public CustomerResponse toResponse(CustomerEntity entity) {
        return new CustomerResponse(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
