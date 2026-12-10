package com.shopcore.user.dto;

import jakarta.validation.constraints.*;

public record UserUpdateRequest(
        @NotNull @Positive Long id,
        @NotBlank String name,
        @NotBlank String surname,
        @NotBlank String username,
        @Size(min = 8) String password,
        @NotBlank @Email String email

) {
}
