package com.shopcore.user.dto;

import com.shopcore.user.model.User;

import java.time.Instant;

public record UserResponse (
    Long id,
    String name,
    String surname,
    String username,
    String email,
    Instant createdAt,
    Instant modifiedAt
){
    public static UserResponse from(User user){
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getSurname(),
                user.getUsername(),
                user.getEmail(),
                user.getCreatedAt(),
                user.getModifiedAt()
        );
    }
}
