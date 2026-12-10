package com.shopcore.inventory.controller;

import com.shopcore.common.api.ApiResponse;
import com.shopcore.common.api.PageData;
import com.shopcore.common.api.PaginationRequest;
import com.shopcore.inventory.dto.*;
import com.shopcore.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<StockResponse>> addStock(@Valid @RequestBody StockAddRequest request){
        StockResponse updated = inventoryService.addStock(request);
        return ResponseEntity.ok(ApiResponse.ok("inventory.stockUpdated", updated));
    }

    @PostMapping("/list")
    public ResponseEntity<ApiResponse<PageData<StockResponse>>> getAllStock(@Valid @RequestBody StockListRequest request){
        Pageable pageable = PaginationRequest.toPageable(request.pagination(), Sort.by("id"));
        PageData<StockResponse> products = inventoryService.getAllStock(pageable);
        return ResponseEntity.ok(ApiResponse.ok("inventory.stockListed", products));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<StockResponse>> getStockById(@Valid @RequestBody StockProductRequest request){
        StockResponse stock = inventoryService.getStock(request.productId());
        return ResponseEntity.ok(ApiResponse.ok("inventory.stockFound", stock));
    }
}
