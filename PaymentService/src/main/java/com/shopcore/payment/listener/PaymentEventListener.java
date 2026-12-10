package com.shopcore.payment.listener;

import com.shopcore.events.PaymentCompletedEvent;
import com.shopcore.events.PaymentFailedEvent;
import com.shopcore.events.StockReservedEvent;
import com.shopcore.events.Topics;
import com.shopcore.payment.dto.PaymentResult;
import com.shopcore.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Bu sınıf bilerek @Transactional değildir: PaymentService kaydı commit eder,
 * olay ancak ondan sonra gönderilir.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventListener {

    private final PaymentService paymentService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = Topics.STOCK_RESERVED)
    public void onStockReserved(StockReservedEvent event) {
        PaymentResult result;
        try {
            result = paymentService.process(event);
        } catch (DataIntegrityViolationException e) {
            // Aynı sipariş eşzamanlı işlenmiş: sonucu diğer işlem yayınlayacak
            log.info("Ödeme eşzamanlı işlenmiş, atlandı: orderId={}", event.orderId());
            return;
        }

        String key = String.valueOf(event.orderId());
        switch (result.status()) {
            case COMPLETED -> {
                kafkaTemplate.send(Topics.PAYMENT_COMPLETED, key,
                        new PaymentCompletedEvent(event.orderId(), result.paymentId()));
                log.info("Ödeme alındı: orderId={}, paymentId={}", event.orderId(), result.paymentId());
            }
            case FAILED -> {
                kafkaTemplate.send(Topics.PAYMENT_FAILED, key,
                        new PaymentFailedEvent(event.orderId(), result.reason()));
                log.info("Ödeme reddedildi: orderId={}, sebep={}", event.orderId(), result.reason());
            }
        }
    }
}
