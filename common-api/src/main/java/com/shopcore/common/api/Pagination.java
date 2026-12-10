package com.shopcore.common.api;

import java.io.Serializable;

public record Pagination(int number, int size, long totalElements, int totalPages) implements Serializable {
}
