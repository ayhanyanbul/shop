package com.shopcore.order.client;

import com.shopcore.common.api.ApiResponse;
import com.shopcore.order.exception.OrderProductNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class ProductClient {

    private final RestClient productRestClient;

    public ProductInfo getProduct(Long productId) {
        try {
            ApiResponse<ProductInfo> body = productRestClient.post()
                    .uri("/api/products/search")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("id", productId))
                    .retrieve()
                    .body(new ParameterizedTypeReference<ApiResponse<ProductInfo>>() {});
            return body.data();
        } catch (HttpClientErrorException.NotFound e) {
            throw new OrderProductNotFoundException(productId);
        }
    }
}
