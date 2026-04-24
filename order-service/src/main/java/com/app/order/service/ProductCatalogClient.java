package com.app.order.service;

import com.app.order.dto.ProductSnapshot;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProductCatalogClient {

    private final RestClient restClient;

    public ProductCatalogClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("http://PRODUCT-SERVICE").build();
    }

    @CircuitBreaker(name = "productService", fallbackMethod = "fallbackProduct")
    public ProductSnapshot getProduct(Long productId) {
        return restClient.get()
                .uri("/internal/products/{id}", productId)
                .retrieve()
                .body(ProductSnapshot.class);
    }

    public ProductSnapshot fallbackProduct(Long productId, Exception exception) {
        throw new IllegalStateException("Product service unavailable for product " + productId, exception);
    }
}

