package com.app.order.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.app.common.event.OrderCreatedEvent;
import com.app.order.dto.CreateOrderRequest;
import com.app.order.dto.OrderResponse;
import com.app.order.dto.ProductSnapshot;
import com.app.order.entity.PurchaseOrder;
import com.app.order.repository.OrderRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductCatalogClient productCatalogClient;

    @Mock
    private OrderEventProducer orderEventProducer;

    @InjectMocks
    private OrderService orderService;

    private CreateOrderRequest request;

    @BeforeEach
    void setUp() {
        request = new CreateOrderRequest();
        request.setUserId(1L);
        request.setProductId(2L);
        request.setQuantity(3);
    }

    @Test
    void createOrderShouldPersistAndPublishEvent() {
        ProductSnapshot snapshot = new ProductSnapshot();
        snapshot.setId(2L);
        snapshot.setPrice(new BigDecimal("49.99"));
        when(productCatalogClient.getProduct(2L)).thenReturn(snapshot);
        when(orderRepository.save(any(PurchaseOrder.class))).thenAnswer(invocation -> {
            PurchaseOrder order = invocation.getArgument(0);
            order.setId(100L);
            order.setStatus("PLACED");
            ReflectionTestUtils.setField(order, "createdAt", java.time.Instant.parse("2026-04-24T19:55:00Z"));
            return order;
        });

        OrderResponse response = orderService.createOrder(request);

        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getTotalAmount()).isEqualByComparingTo("149.97");
        assertThat(response.getStatus()).isEqualTo("PLACED");

        ArgumentCaptor<OrderCreatedEvent> eventCaptor = ArgumentCaptor.forClass(OrderCreatedEvent.class);
        verify(orderEventProducer).publish(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getOrderId()).isEqualTo(100L);
        assertThat(eventCaptor.getValue().getUserId()).isEqualTo(1L);
        assertThat(eventCaptor.getValue().getTotalAmount()).isEqualByComparingTo("149.97");
    }
}
