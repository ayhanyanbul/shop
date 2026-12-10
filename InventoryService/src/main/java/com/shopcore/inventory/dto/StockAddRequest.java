package com.shopcore.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockAddRequest(
    @NotNull @Positive Long productId,
    @Positive int quantity
) {
}
