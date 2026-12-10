package com.shopcore.inventory.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Entity
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long productId;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private int reservedQuantity;

    @Version
    private Long version;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant modifiedAt;

    @Transient
    public int getAvailable() {
        return quantity - reservedQuantity;
    }

    // Stok rezervasyonu yapılabilir mi?
    public boolean canReserve(int q) {
        return q > 0 && getAvailable() >= q;
    }

    // Stok rezervasyonu yap
    public void reserve(int q) {
        if (q <= 0) {
            throw new IllegalStateException(
                    "Rezervasyon miktarı pozitif olmalıdır."
            );
        }

        if (getAvailable() < q) {
            throw new IllegalStateException(
                    "Yeterli stok bulunmuyor."
            );
        }

        reservedQuantity += q;
    }

    // Rezervasyonu serbest bırak
    public void release(int q) {
        if (q <= 0) {
            throw new IllegalStateException(
                    "Serbest bırakılacak miktar pozitif olmalıdır."
            );
        }

        if (reservedQuantity < q) {
            throw new IllegalStateException(
                    "Serbest bırakılacak rezervasyon miktarı yetersiz."
            );
        }

        reservedQuantity -= q;
    }

    // Rezervasyonu gerçek satışa dönüştür
    public void commit(int q) {
        if (q <= 0) {
            throw new IllegalStateException(
                    "Satış miktarı pozitif olmalıdır."
            );
        }

        if (reservedQuantity < q || quantity < q) {
            throw new IllegalStateException(
                    "Commit işlemi için yeterli stok rezervasyonu bulunmuyor."
            );
        }

        quantity -= q;
        reservedQuantity -= q;
    }
}


