package com.shopcore.events;

import java.math.BigDecimal;

public record StockReservedEvent(
        Long orderId,
        Long userId,
        BigDecimal totalAmount
) {}
