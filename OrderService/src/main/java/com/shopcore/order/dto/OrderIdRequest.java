package com.shopcore.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderIdRequest(
        @NotNull @Positive Long id
) {
}
