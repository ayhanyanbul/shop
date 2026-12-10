package com.shopcore.inventory.service;

import com.shopcore.common.api.PageData;
import com.shopcore.inventory.dto.StockAddRequest;
import com.shopcore.inventory.dto.StockResponse;
import com.shopcore.inventory.exception.StockNotFoundException;
import com.shopcore.inventory.model.Stock;
import com.shopcore.inventory.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final StockRepository stockRepository;

    @Transactional
    public StockResponse addStock(StockAddRequest request) {
        Stock stock = stockRepository.findByProductId(request.productId())
                .orElseThrow(() -> new StockNotFoundException(request.productId()));
        stock.setQuantity(stock.getQuantity() + request.quantity());
        return StockResponse.from(stockRepository.save(stock));
    }

    public PageData<StockResponse> getAllStock(Pageable pageable) {
        return PageData.from(stockRepository.findAll(pageable).map(StockResponse::from));
    }

    public StockResponse getStock(Long productId){
        Stock stock = stockRepository.findByProductId(productId)
                .orElseThrow(() -> new StockNotFoundException(productId));
        return StockResponse.from(stock);
    }
}
