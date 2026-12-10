package com.shopcore.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductUpdateRequest(
        @NotNull(message = "ID is required") @Positive(message = "ID must be positive") Long id,
        @NotBlank(message = "Name is required") String name,
        @Size(max = 1000) String description,
        @NotNull(message = "Price is required") @Positive(message = "Price must be positive") BigDecimal price,
        @NotBlank(message = "Category is required") String category
) {
}
