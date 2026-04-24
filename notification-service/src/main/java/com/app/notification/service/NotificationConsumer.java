package com.app.notification.service;

import com.app.common.event.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    @KafkaListener(topics = "order-topic", groupId = "notification-service")
    public void consume(OrderCreatedEvent event) {
        log.info("Received order event for orderId={}, userId={}, total={}",
                event.getOrderId(), event.getUserId(), event.getTotalAmount());
    }
}

