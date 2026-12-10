package com.shopcore.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockProductRequest(
        @NotNull @Positive Long productId
) {
}
