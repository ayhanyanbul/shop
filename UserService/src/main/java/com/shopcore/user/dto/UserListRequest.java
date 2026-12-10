package com.shopcore.user.dto;

import com.shopcore.common.api.PaginationRequest;
import jakarta.validation.Valid;

public record UserListRequest(
        @Valid PaginationRequest pagination
) {
}
