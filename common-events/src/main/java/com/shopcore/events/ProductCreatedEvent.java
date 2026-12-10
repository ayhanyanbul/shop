package com.shopcore.events;

import java.time.Instant;

public record ProductCreatedEvent(
        Long productId,
        String name,
        Instant createdAt
) {}
