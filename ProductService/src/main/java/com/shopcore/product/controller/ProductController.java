package com.shopcore.product.controller;

import com.shopcore.common.api.ApiResponse;
import com.shopcore.common.api.PageData;
import com.shopcore.common.api.PaginationRequest;
import com.shopcore.product.dto.*;
import com.shopcore.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> newProduct(@Valid @RequestBody ProductRequest request){
        ProductResponse created = productService.createProduct(request);
        return ResponseEntity.status(CREATED).body(ApiResponse.created(created));
    }

    @PostMapping("/update")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(@Valid @RequestBody ProductUpdateRequest request){
        ProductResponse updated = productService.updateProduct(request);
        return ResponseEntity.ok(ApiResponse.ok("product.productUpdated", updated));
    }

    @PostMapping("/list")
    public ResponseEntity<ApiResponse<PageData<ProductResponse>>> getAllProduct(@Valid @RequestBody ProductListRequest request){
        Pageable pageable = PaginationRequest.toPageable(request.pagination(), Sort.by("id"));
        PageData<ProductResponse> products = productService.getAllProducts(pageable);
        return ResponseEntity.ok(ApiResponse.ok("product.productListed", products));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@Valid @RequestBody ProductIdRequest request){
        ProductResponse product = productService.getProduct(request.id());
        return ResponseEntity.ok(ApiResponse.ok("product.productFound", product));
    }

    @PostMapping("/delete")
    public ResponseEntity<ApiResponse<Void>> deleteProductById(@Valid @RequestBody ProductIdRequest request){
        productService.deleteProduct(request.id());
        return ResponseEntity.ok(ApiResponse.ok("product.productDeleted", null));
    }
}
