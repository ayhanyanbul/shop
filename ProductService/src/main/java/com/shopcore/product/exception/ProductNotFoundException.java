package com.shopcore.product.exception;

import com.shopcore.common.api.NotFoundException;

public class ProductNotFoundException extends NotFoundException {

    public ProductNotFoundException(Long id) {
        super("product.notFound", String.valueOf(id));
    }
}
