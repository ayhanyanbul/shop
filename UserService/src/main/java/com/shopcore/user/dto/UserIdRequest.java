package com.shopcore.user.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UserIdRequest(
        @NotNull @Positive Long id
) {
}
