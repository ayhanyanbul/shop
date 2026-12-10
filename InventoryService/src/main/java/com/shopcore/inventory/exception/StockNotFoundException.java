package com.shopcore.inventory.exception;

import com.shopcore.common.api.NotFoundException;

public class StockNotFoundException extends NotFoundException {

    public StockNotFoundException(Long productId) {
        super("inventory.notFound", String.valueOf(productId));
    }
}
