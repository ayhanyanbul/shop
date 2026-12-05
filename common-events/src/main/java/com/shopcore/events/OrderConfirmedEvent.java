package com.shopcore.events;

public record OrderConfirmedEvent(Long orderId, Long userId) {}
