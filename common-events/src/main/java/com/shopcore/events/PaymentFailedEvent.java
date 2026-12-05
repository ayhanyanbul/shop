package com.shopcore.events;

public record PaymentFailedEvent(Long orderId, String reason) {}
