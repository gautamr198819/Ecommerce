package com.app.order.service;

import com.app.common.event.OrderCreatedEvent;
import com.app.order.dto.CreateOrderRequest;
import com.app.order.dto.OrderResponse;
import com.app.order.dto.ProductSnapshot;
import com.app.order.entity.PurchaseOrder;
import com.app.order.repository.OrderRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductCatalogClient productCatalogClient;
    private final OrderEventProducer orderEventProducer;

    public OrderService(OrderRepository orderRepository, ProductCatalogClient productCatalogClient, OrderEventProducer orderEventProducer) {
        this.orderRepository = orderRepository;
        this.productCatalogClient = productCatalogClient;
        this.orderEventProducer = orderEventProducer;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        ProductSnapshot product = productCatalogClient.getProduct(request.getProductId());
        if (product == null || product.getPrice() == null) {
            throw new IllegalStateException("Unable to validate product " + request.getProductId());
        }

        BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        PurchaseOrder order = new PurchaseOrder();
        order.setUserId(request.getUserId());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(total);
        order.setStatus("PLACED");
        PurchaseOrder savedOrder = orderRepository.save(order);

        orderEventProducer.publish(new OrderCreatedEvent(
                savedOrder.getId(),
                savedOrder.getUserId(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getTotalAmount(),
                savedOrder.getCreatedAt()
        ));

        return new OrderResponse(
                savedOrder.getId(),
                savedOrder.getUserId(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getTotalAmount(),
                savedOrder.getStatus(),
                savedOrder.getCreatedAt()
        );
    }
}

