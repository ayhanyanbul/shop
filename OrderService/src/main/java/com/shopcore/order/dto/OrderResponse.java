package com.shopcore.order.dto;

import com.shopcore.order.model.Order;
import com.shopcore.order.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        Long userId,
        OrderStatus status,
        BigDecimal totalAmount,
        String cancelReason,
        List<OrderLineResponse> items,
        Instant createdAt
) {
    /** Kalemler lazy yüklenir, bu metot transaction içinde çağrılmalıdır. */
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCancelReason(),
                order.getItems().stream().map(OrderLineResponse::from).toList(),
                order.getCreatedAt()
        );
    }
}
