package com.shopcore.payment.dto;

/**
 * Bir siparişin ödeme sonucu. Aynı sipariş için olay tekrar gelirse servis,
 * yeni ödeme yapmak yerine saklı sonucu aynen döndürür; listener da bu sonucu
 * yeniden yayınlar (alıcılar idempotent olduğu için zararsızdır).
 */
public record PaymentResult(Status status, Long paymentId, String reason) {

    public enum Status { COMPLETED, FAILED }

    public static PaymentResult completed(Long paymentId) {
        return new PaymentResult(Status.COMPLETED, paymentId, null);
    }

    public static PaymentResult failed(Long paymentId, String reason) {
        return new PaymentResult(Status.FAILED, paymentId, reason);
    }
}
