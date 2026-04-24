package com.app.product.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.app.common.exception.ResourceNotFoundException;
import com.app.product.dto.ProductRequest;
import com.app.product.dto.ProductResponse;
import com.app.product.entity.Product;
import com.app.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private ProductRequest request;

    @BeforeEach
    void setUp() {
        request = new ProductRequest();
        request.setName("Laptop");
        request.setDescription("16GB RAM");
        request.setPrice(new BigDecimal("1499.99"));
        request.setStock(8);
    }

    @Test
    void createShouldPersistAndMapResponse() {
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            product.setId(1L);
            return product;
        });

        ProductResponse response = productService.create(request);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Laptop");
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getPrice()).isEqualByComparingTo("1499.99");
    }

    @Test
    void getByIdShouldReturnProductWhenPresent() {
        Product product = buildProduct(3L, "Phone", new BigDecimal("999.99"));
        when(productRepository.findById(3L)).thenReturn(Optional.of(product));

        ProductResponse response = productService.getById(3L);

        assertThat(response.getId()).isEqualTo(3L);
        assertThat(response.getName()).isEqualTo("Phone");
    }

    @Test
    void updateShouldMutateExistingProduct() {
        Product existing = buildProduct(7L, "Old", new BigDecimal("10.00"));
        when(productRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        ProductResponse response = productService.update(7L, request);

        assertThat(existing.getName()).isEqualTo("Laptop");
        assertThat(existing.getPrice()).isEqualByComparingTo("1499.99");
        assertThat(response.getStock()).isEqualTo(8);
    }

    @Test
    void getAllShouldReturnMappedProducts() {
        when(productRepository.findAll()).thenReturn(List.of(
                buildProduct(1L, "Phone", new BigDecimal("999.99")),
                buildProduct(2L, "Tablet", new BigDecimal("499.99"))
        ));

        List<ProductResponse> products = productService.getAll();

        assertThat(products).hasSize(2);
        assertThat(products).extracting(ProductResponse::getName).containsExactly("Phone", "Tablet");
    }

    @Test
    void getByIdShouldThrowWhenMissing() {
        when(productRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getById(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("404");
    }

    private Product buildProduct(Long id, String name, BigDecimal price) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setDescription(name + " description");
        product.setPrice(price);
        product.setStock(5);
        return product;
    }
}

