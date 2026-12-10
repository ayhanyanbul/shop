package com.shopcore.inventory.dto;

import com.shopcore.inventory.model.Stock;

public record StockResponse(
        Long productId,
        int quantity,
        int reservedQuantity,
        int available
) {
    public static StockResponse from(Stock stock) {
        return new StockResponse(
                stock.getProductId(),
                stock.getQuantity(),
                stock.getReservedQuantity(),
                stock.getAvailable()
        );
    }
}