package com.shopcore.order.controller;

import com.shopcore.common.api.ApiResponse;
import com.shopcore.common.api.PageData;
import com.shopcore.common.api.PaginationRequest;
import com.shopcore.order.dto.OrderIdRequest;
import com.shopcore.order.dto.OrderListRequest;
import com.shopcore.order.dto.OrderRequest;
import com.shopcore.order.dto.OrderResponse;
import com.shopcore.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> newOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse created = orderService.createOrder(request);
        return ResponseEntity.status(CREATED).body(ApiResponse.created(created));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@Valid @RequestBody OrderIdRequest request) {
        OrderResponse order = orderService.getOrder(request.id());
        return ResponseEntity.ok(ApiResponse.ok("order.found", order));
    }

    @PostMapping("/list")
    public ResponseEntity<ApiResponse<PageData<OrderResponse>>> getAllOrders(@Valid @RequestBody OrderListRequest request) {
        Pageable pageable = PaginationRequest.toPageable(request.pagination(), Sort.by("id").descending());
        PageData<OrderResponse> orders = orderService.getAllOrders(pageable);
        return ResponseEntity.ok(ApiResponse.ok("order.listed", orders));
    }
}
