package com.shopcore.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest (
        @NotBlank String name,
        @NotBlank String surname,
        @NotBlank String username,
        @NotBlank @Size(min = 8) String password,
        @NotBlank @Email String email

) {
}
