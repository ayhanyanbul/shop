package com.shopcore.user.exception;

import com.shopcore.common.api.NotFoundException;

public class UserNotFoundException extends NotFoundException {
    public UserNotFoundException(Long id) {
        super("user.notFound", String.valueOf(id));
    }
}
