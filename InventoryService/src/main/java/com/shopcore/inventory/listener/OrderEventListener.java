package com.shopcore.inventory.listener;

import com.shopcore.events.OrderCancelledEvent;
import com.shopcore.events.OrderConfirmedEvent;
import com.shopcore.events.OrderCreatedEvent;
import com.shopcore.events.StockFailedEvent;
import com.shopcore.events.StockReservedEvent;
import com.shopcore.events.Topics;
import com.shopcore.inventory.service.ReservationResult;
import com.shopcore.inventory.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Sipariş akışındaki olayları dinler. Bu sınıf bilerek @Transactional değildir:
 * ReservationService işlemi tamamlayıp commit eder, olay ancak ondan sonra gönderilir.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final ReservationService reservationService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = Topics.ORDER_CREATED)
    public void onOrderCreated(OrderCreatedEvent event) {
        ReservationResult result = reservationService.reserve(event);
        String key = String.valueOf(event.orderId());

        switch (result.status()) {
            case RESERVED -> {
                kafkaTemplate.send(Topics.STOCK_RESERVED, key,
                        new StockReservedEvent(event.orderId(), event.userId(), event.totalAmount()));
                log.info("Stok ayrıldı: orderId={}", event.orderId());
            }
            case FAILED -> {
                kafkaTemplate.send(Topics.STOCK_FAILED, key,
                        new StockFailedEvent(event.orderId(), result.reason()));
                log.info("Stok ayrılamadı: orderId={}, sebep={}", event.orderId(), result.reason());
            }
            case ALREADY_PROCESSED ->
                    log.info("Sipariş zaten işlendi, atlandı: orderId={}", event.orderId());
        }
    }

    @KafkaListener(topics = Topics.ORDER_CONFIRMED)
    public void onOrderConfirmed(OrderConfirmedEvent event) {
        reservationService.confirm(event.orderId());
    }

    @KafkaListener(topics = Topics.ORDER_CANCELLED)
    public void onOrderCancelled(OrderCancelledEvent event) {
        reservationService.release(event.orderId());
    }
}
