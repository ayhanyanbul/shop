package com.shopcore.events;

public final class Topics {
    private Topics() {}

    public static final String ORDER_CREATED = "order.created";
    public static final String STOCK_RESERVED = "stock.reserved";
    public static final String STOCK_FAILED = "stock.failed";
    public static final String PAYMENT_COMPLETED = "payment.completed";
    public static final String PAYMENT_FAILED = "payment.failed";
    public static final String ORDER_CONFIRMED = "order.confirmed";
    public static final String ORDER_CANCELLED = "order.cancelled";
    public static final String USER_CREATED = "user.created";
    public static final String PRODUCT_CREATED = "product.created";
}
