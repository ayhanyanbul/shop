package com.shopcore.payment.service;

import com.shopcore.events.StockReservedEvent;
import com.shopcore.payment.dto.PaymentResult;
import com.shopcore.payment.model.Payment;
import com.shopcore.payment.model.PaymentStatus;
import com.shopcore.payment.repository.PaymentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BigDecimal maxAmount;

    public PaymentService(PaymentRepository paymentRepository, @Value("${payment.max-amount}") BigDecimal maxAmount) {
        this.paymentRepository = paymentRepository;
        this.maxAmount = maxAmount;
    }

    /**
     * Sahte ödeme: tutar limiti aşıyorsa reddedilir, aksi halde kabul edilir.
     * Sonuç (başarılı ya da başarısız) her zaman kaydedilir; orderId unique olduğu için
     * aynı siparişten ikinci kez tahsilat yapılamaz.
     */
    @Transactional
    public PaymentResult process(StockReservedEvent event) {
        Payment existing = paymentRepository.findByOrderId(event.orderId()).orElse(null);
        if (existing != null) {
            log.info("Ödeme zaten işlenmiş, saklı sonuç döndürülüyor: orderId={}, status={}",
                    event.orderId(), existing.getStatus());
            return toResult(existing);
        }

        boolean overLimit = event.totalAmount().compareTo(maxAmount) > 0;

        Payment payment = Payment.builder()
                .orderId(event.orderId())
                .userId(event.userId())
                .amount(event.totalAmount())
                .status(overLimit ? PaymentStatus.FAILED : PaymentStatus.COMPLETED)
                .failureReason(overLimit
                        ? "Payment limit exceeded: amount=" + event.totalAmount().toPlainString()
                                + ", limit=" + maxAmount.toPlainString()
                        : null)
                .build();

        return toResult(paymentRepository.save(payment));
    }

    private PaymentResult toResult(Payment payment) {
        return payment.getStatus() == PaymentStatus.COMPLETED
                ? PaymentResult.completed(payment.getId())
                : PaymentResult.failed(payment.getId(), payment.getFailureReason());
    }
}
