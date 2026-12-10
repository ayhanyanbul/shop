package com.shopcore.inventory.dto;

import com.shopcore.common.api.PaginationRequest;
import jakarta.validation.Valid;

public record StockListRequest(
        @Valid PaginationRequest pagination
) {
}
