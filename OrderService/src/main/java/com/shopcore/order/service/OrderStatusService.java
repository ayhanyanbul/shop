package com.shopcore.order.service;

import com.shopcore.events.OrderCancelledEvent;
import com.shopcore.events.OrderConfirmedEvent;
import com.shopcore.events.OrderItem;
import com.shopcore.order.model.Order;
import com.shopcore.order.model.OrderStatus;
import com.shopcore.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderStatusService {

    private final OrderRepository orderRepository;

    @Transactional
    public Optional<OrderCancelledEvent> cancel(Long orderId, String reason){
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.info("Sipariş bulunamadı: orderId={}", orderId);
            return Optional.empty();
        }

        if(order.getStatus() != OrderStatus.PENDING){
            log.info("Sipariş zaten işlenmiş, atlandı: orderId={}", orderId);
            return Optional.empty();
        }

        order.cancel(reason);

        List<OrderItem> items = order.getItems().stream()
                .map(l -> new OrderItem(l.getProductId(), l.getQuantity()))
                .toList();
        return Optional.of(new OrderCancelledEvent(order.getId(), order.getUserId(), items, reason));
    }

    /**
     * Ödeme alınınca siparişi onaylar. Sipariş yoksa ya da PENDING değilse
     * (örn. olay tekrar geldi) hiçbir şey yapmaz ve boş döner.
     */
    @Transactional
    public Optional<OrderConfirmedEvent> confirm(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.info("Sipariş bulunamadı: orderId={}", orderId);
            return Optional.empty();
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            log.info("Sipariş zaten işlenmiş, atlandı: orderId={}, status={}", orderId, order.getStatus());
            return Optional.empty();
        }

        order.confirm();
        return Optional.of(new OrderConfirmedEvent(order.getId(), order.getUserId()));
    }
}
