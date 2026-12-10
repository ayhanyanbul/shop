package com.shopcore.product.dto;

import com.shopcore.common.api.PaginationRequest;
import jakarta.validation.Valid;

public record ProductListRequest(
        @Valid PaginationRequest pagination
) { }
