package com.shopcore.order.service;

import com.shopcore.common.api.PageData;
import com.shopcore.events.OrderCreatedEvent;
import com.shopcore.events.Topics;
import com.shopcore.order.client.ProductClient;
import com.shopcore.order.client.ProductInfo;
import com.shopcore.order.dto.OrderItemRequest;
import com.shopcore.order.dto.OrderRequest;
import com.shopcore.order.dto.OrderResponse;
import com.shopcore.order.exception.OrderNotFoundException;
import com.shopcore.order.model.Order;
import com.shopcore.order.model.OrderLine;
import com.shopcore.order.model.OrderStatus;
import com.shopcore.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Bilerek @Transactional değil: ürün fiyatları için HTTP çağrısı yapılırken
     * veritabanı bağlantısı tutulmaz. Kayıt kendi transaction'ında commit olur,
     * olay ancak ondan sonra gönderilir.
     */
    public OrderResponse createOrder(OrderRequest request) {
        // Aynı ürün birden çok satırda gelebilir: birleştir, productId sırasına diz
        Map<Long, Integer> needed = new TreeMap<>();
        for (OrderItemRequest item : request.items()) {
            needed.merge(item.productId(), item.quantity(), Integer::sum);
        }

        // Fiyatı sunucu belirler ve siparişe kopyalar (istemcinin fiyatına güvenilmez)
        List<OrderLine> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : needed.entrySet()) {
            ProductInfo product = productClient.getProduct(entry.getKey());
            OrderLine line = new OrderLine(entry.getKey(), entry.getValue(), product.price());
            lines.add(line);
            total = total.add(product.price().multiply(BigDecimal.valueOf(entry.getValue())));
        }

        Order saved = orderRepository.save(Order.builder()
                .userId(request.userId())
                .status(OrderStatus.PENDING)
                .totalAmount(total)
                .items(lines)
                .build());

        kafkaTemplate.send(Topics.ORDER_CREATED, String.valueOf(saved.getId()),
                new OrderCreatedEvent(
                        saved.getId(),
                        saved.getUserId(),
                        saved.getItems().stream()
                                .map(l -> new com.shopcore.events.OrderItem(l.getProductId(), l.getQuantity()))
                                .toList(),
                        saved.getTotalAmount()));
        log.info("Sipariş oluşturuldu: orderId={}, userId={}, toplam={}",
                saved.getId(), saved.getUserId(), saved.getTotalAmount());

        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public PageData<OrderResponse> getAllOrders(Pageable pageable) {
        return PageData.from(orderRepository.findAll(pageable).map(OrderResponse::from));
    }


}
