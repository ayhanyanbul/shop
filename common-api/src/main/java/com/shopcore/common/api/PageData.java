package com.shopcore.common.api;

import org.springframework.data.domain.Page;

import java.io.Serializable;
import java.util.List;

public record PageData<T>(List<T> items, Pagination pagination) implements Serializable {

    public static <T> PageData<T> from(Page<T> page) {
        return new PageData<>(
                page.getContent(),
                new Pagination(page.getNumber() + 1, page.getSize(), page.getTotalElements(), page.getTotalPages())
        );
    }
}
