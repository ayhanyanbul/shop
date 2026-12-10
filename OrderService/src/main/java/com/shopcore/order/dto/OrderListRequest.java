package com.shopcore.order.dto;

import com.shopcore.common.api.PaginationRequest;
import jakarta.validation.Valid;

public record OrderListRequest(
        @Valid PaginationRequest pagination
) {
}
