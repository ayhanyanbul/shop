package com.shopcore.inventory.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationItem {
    @Column(nullable = false)
    private Long productId;
    @Column(nullable = false)
    private int quantity;
}