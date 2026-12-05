package com.shopcore.events;

public record StockFailedEvent(Long orderId, String reason) {}
