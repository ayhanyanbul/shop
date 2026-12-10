package com.shopcore.inventory.listener;

import com.shopcore.events.ProductCreatedEvent;
import com.shopcore.events.Topics;
import com.shopcore.inventory.model.Stock;
import com.shopcore.inventory.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductEventListener {

    private final StockRepository stockRepository;

    @KafkaListener(topics = Topics.PRODUCT_CREATED)
    public void onProductCreated(ProductCreatedEvent event) {
        if (stockRepository.existsByProductId(event.productId())) {
            log.info("Stok kaydı zaten var, atlandı: productId={}", event.productId());
            return;
        }
        try {
            stockRepository.save(Stock.builder()
                    .productId(event.productId())
                    .quantity(0)
                    .reservedQuantity(0)
                    .build());
            log.info("Stok kaydı oluşturuldu: productId={}", event.productId());
        } catch (DataIntegrityViolationException e) {
            log.info("Stok kaydı eşzamanlı oluşturulmuş, atlandı: productId={}", event.productId());
        }
    }
}