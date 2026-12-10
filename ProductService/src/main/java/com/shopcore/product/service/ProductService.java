package com.shopcore.product.service;

import com.shopcore.common.api.PageData;
import com.shopcore.events.ProductCreatedEvent;
import com.shopcore.events.Topics;
import com.shopcore.events.UserCreatedEvent;
import com.shopcore.product.dto.ProductRequest;
import com.shopcore.product.dto.ProductResponse;
import com.shopcore.product.dto.ProductUpdateRequest;
import com.shopcore.product.exception.ProductNotFoundException;
import com.shopcore.product.model.Product;
import com.shopcore.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @CacheEvict(cacheNames = {"productList", "product"}, allEntries = true)
    public ProductResponse createProduct(ProductRequest request){
        Product product = Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .category(request.category())
                .build();

        Product saved = productRepository.save(product);

        kafkaTemplate.send(
                Topics.PRODUCT_CREATED,
                String.valueOf(saved.getId()),
                new ProductCreatedEvent(saved.getId(), saved.getName(), saved.getCreatedAt()));

        return ProductResponse.from(saved);
    }

    @Cacheable(cacheNames = "product", key = "#id")
    public ProductResponse getProduct(Long id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return ProductResponse.from(product);
    }

    @Cacheable(cacheNames = "productList", key = "#pageable.pageNumber + ':' + #pageable.pageSize")
    public PageData<ProductResponse> getAllProducts(Pageable pageable) {
        return PageData.from(productRepository.findAll(pageable).map(ProductResponse::from));
    }

    @CacheEvict(cacheNames = {"productList", "product"}, allEntries = true)
    public ProductResponse updateProduct(ProductUpdateRequest request){
        Product product = productRepository.findById(request.id()).orElseThrow(()->new ProductNotFoundException(request.id()));

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategory(request.category());

        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    @CacheEvict(cacheNames = {"productList", "product"}, allEntries = true)
    public void deleteProduct(Long id){
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }
}
