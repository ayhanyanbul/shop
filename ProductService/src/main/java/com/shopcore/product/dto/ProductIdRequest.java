package com.shopcore.product.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductIdRequest(@NotNull @Positive Long id) { }
