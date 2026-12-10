package com.shopcore.order.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column
    private String cancelReason;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant modifiedAt;

    @Version
    private Long version;

    @ElementCollection
    @CollectionTable(name = "order_line", joinColumns = @JoinColumn(name = "order_id"))
    @Builder.Default
    private List<OrderLine> items = new ArrayList<>();

    public void confirm() {
        if (status != OrderStatus.PENDING) throw new IllegalStateException("Sipariş yalnızca PENDING durumundayken onaylanabilir: " + status);
        status = OrderStatus.CONFIRMED;
    }
    public void cancel(String reason) {
        if (status != OrderStatus.PENDING) throw new IllegalStateException("Sipariş yalnızca PENDING durumundayken iptal edilebilir: " + status);
        status = OrderStatus.CANCELLED;
        cancelReason = reason;
    }

}

