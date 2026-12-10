package com.shopcore.order.client;

import java.math.BigDecimal;

/** ProductService cevabından OrderService'in ihtiyaç duyduğu alanlar. */
public record ProductInfo(
        Long id,
        String name,
        BigDecimal price
) {}
