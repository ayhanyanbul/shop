package com.shopcore.order.dto;

import com.shopcore.order.model.OrderLine;

import java.math.BigDecimal;

public record OrderLineResponse(
        Long productId,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
    public static OrderLineResponse from(OrderLine line) {
        return new OrderLineResponse(
                line.getProductId(),
                line.getQuantity(),
                line.getUnitPrice(),
                line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity()))
        );
    }
}
