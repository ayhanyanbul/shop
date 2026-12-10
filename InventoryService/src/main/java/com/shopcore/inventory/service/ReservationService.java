package com.shopcore.inventory.service;

import com.shopcore.events.OrderCreatedEvent;
import com.shopcore.events.OrderItem;
import com.shopcore.inventory.model.Reservation;
import com.shopcore.inventory.model.ReservationItem;
import com.shopcore.inventory.model.ReservationStatus;
import com.shopcore.inventory.model.Stock;
import com.shopcore.inventory.repository.ReservationRepository;
import com.shopcore.inventory.repository.StockRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final StockRepository stockRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public ReservationResult reserve(OrderCreatedEvent event){
        if (reservationRepository.findByOrderId(event.orderId()).isPresent()) {
            return ReservationResult.alreadyProcessed();
        }
        Map<Long, Integer> needed = new TreeMap<>();
        for (OrderItem item : event.items()) {
            needed.merge(item.productId(), item.quantity(), Integer::sum);
        }

        Map<Long, Stock> stocks = new TreeMap<>();
        for (Map.Entry<Long, Integer> entry : needed.entrySet()) {
            Long productId = entry.getKey();
            int quantity = entry.getValue();

            Stock stock = stockRepository.findByProductId(productId).orElse(null);
            if (stock == null) {
                return ReservationResult.failed("Stock record not found for product " + productId);
            }
            if (!stock.canReserve(quantity)) {
                return ReservationResult.failed("Insufficient stock for product " + productId
                        + ": available=" + stock.getAvailable() + ", requested=" + quantity);
            }
            stocks.put(productId, stock);
        }

        List<ReservationItem> items = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : needed.entrySet()) {
            stocks.get(entry.getKey()).reserve(entry.getValue());
            items.add(new ReservationItem(entry.getKey(), entry.getValue()));
        }

        reservationRepository.save(Reservation.builder()
                .orderId(event.orderId())
                .status(ReservationStatus.RESERVED)
                .items(items)
                .build());

        return ReservationResult.reserved();
    }

    @Transactional
    public void confirm(Long orderId) {
        // rezervasyon yoksa veya status != RESERVED ise log + return
        // her kalem için stock.commit(q); status = CONFIRMED
        Reservation reservation = reservationRepository.findByOrderId(orderId).orElse(null);
        if (reservation == null) {
            log.info("Rezervasyon bulunamadı: orderId={}", orderId);
            return;
        }
        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            log.info("Rezervasyon zaten işlenmiş: orderId={}, status={}", orderId, reservation.getStatus());
            return;
        }

        for (ReservationItem item : reservation.getItems()) {
            Stock stock = stockRepository.findByProductId(item.getProductId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Stock record missing for reserved product " + item.getProductId()));
            stock.commit(item.getQuantity());
        }
        reservation.setStatus(ReservationStatus.CONFIRMED);

    }

    @Transactional
    public void release(Long orderId) {
        Reservation reservation = reservationRepository.findByOrderId(orderId).orElse(null);
        if (reservation == null) {
            log.info("Rezervasyon bulunamadı: orderId={}", orderId);
            return;
        }
        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            log.info("Rezervasyon zaten işlenmiş: orderId={}, status={}", orderId, reservation.getStatus());
            return;
        }

        for (ReservationItem item : reservation.getItems()) {
            Stock stock = stockRepository.findByProductId(item.getProductId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Stock record missing for reserved product " + item.getProductId()));
            stock.release(item.getQuantity());
        }
        reservation.setStatus(ReservationStatus.RELEASED);
    }
}

