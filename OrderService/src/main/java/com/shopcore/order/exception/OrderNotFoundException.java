package com.shopcore.order.exception;

import com.shopcore.common.api.NotFoundException;

public class OrderNotFoundException extends NotFoundException {

    public OrderNotFoundException(Long orderId) {
        super("order.notFound", String.valueOf(orderId));
    }
}
