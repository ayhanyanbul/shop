package com.shopcore.events;

import java.util.List;

public record OrderCancelledEvent(
        Long orderId,
        Long userId,
        List<OrderItem> items,
        String reason
) {}
