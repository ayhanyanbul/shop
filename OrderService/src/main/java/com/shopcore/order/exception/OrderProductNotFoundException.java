package com.shopcore.order.exception;

import com.shopcore.common.api.NotFoundException;

public class OrderProductNotFoundException extends NotFoundException {

    public OrderProductNotFoundException(Long productId) {
        super("order.productNotFound", String.valueOf(productId));
    }
}
