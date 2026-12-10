package com.shopcore.product.dto;

import com.shopcore.product.model.Product;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
    Long id,
    String name,
    String description,
    BigDecimal price,
    String category,
    Instant createdAt,
    Instant modifiedAt
) implements Serializable {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.getCreatedAt(),
                product.getModifiedAt()
        );
    }
}
