package com.lokesh.customermanagement.customer;

import java.time.Instant;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone,
        Instant createdAt,
        Instant updatedAt
) {
}
