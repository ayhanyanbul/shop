package com.shopcore.events;

public record PaymentCompletedEvent(Long orderId, Long paymentId) {}
