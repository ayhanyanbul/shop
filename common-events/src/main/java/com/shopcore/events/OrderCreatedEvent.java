package com.shopcore.events;

import java.math.BigDecimal;
import java.util.List;

public record OrderCreatedEvent(
        Long orderId,
        Long userId,
        List<OrderItem> items,
        BigDecimal totalAmount
) {}
