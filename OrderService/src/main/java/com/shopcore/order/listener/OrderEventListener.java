package com.shopcore.order.listener;

import com.shopcore.events.OrderCancelledEvent;
import com.shopcore.events.OrderConfirmedEvent;
import com.shopcore.events.PaymentCompletedEvent;
import com.shopcore.events.PaymentFailedEvent;
import com.shopcore.events.StockFailedEvent;
import com.shopcore.events.Topics;
import com.shopcore.order.service.OrderStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Saga sonuçlarını dinler ve siparişi kapatır. Bu sınıf bilerek @Transactional değildir:
 * OrderStatusService durumu commit eder, olay ancak ondan sonra gönderilir.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final OrderStatusService orderStatusService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /** Stok ayrılamadı: siparişi iptal et. */
    @KafkaListener(topics = Topics.STOCK_FAILED)
    public void onStockFailed(StockFailedEvent event) {
        cancelOrder(event.orderId(), event.reason());
    }

    /** Ödeme reddedildi: siparişi iptal et (Inventory ayrılan stoğu bırakır). */
    @KafkaListener(topics = Topics.PAYMENT_FAILED)
    public void onPaymentFailed(PaymentFailedEvent event) {
        cancelOrder(event.orderId(), event.reason());
    }

    /** Ödeme alındı: siparişi onayla (Inventory stoğu kalıcı düşer). */
    @KafkaListener(topics = Topics.PAYMENT_COMPLETED)
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        Optional<OrderConfirmedEvent> confirmed = orderStatusService.confirm(event.orderId());
        confirmed.ifPresent(e -> {
            kafkaTemplate.send(Topics.ORDER_CONFIRMED, String.valueOf(event.orderId()), e);
            log.info("Sipariş onaylandı: orderId={}, paymentId={}", event.orderId(), event.paymentId());
        });
    }

    private void cancelOrder(Long orderId, String reason) {
        Optional<OrderCancelledEvent> cancelled = orderStatusService.cancel(orderId, reason);
        cancelled.ifPresent(e -> {
            kafkaTemplate.send(Topics.ORDER_CANCELLED, String.valueOf(orderId), e);
            log.info("Sipariş iptal edildi: orderId={}, sebep={}", orderId, reason);
        });
    }
}
