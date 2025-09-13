package com.example.order_service.service;

import com.callanga.booking_service.event.BookingEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class OrderService {

    @KafkaListener(topics = "booking", groupId = "order-service")
    public void orderEvent(BookingEvent bookingEvent) {
        log.info("Booking event received: " + bookingEvent);

        // Create Order object for DB
        Order order = createOrder(bookingEvent);
        // Update Inventory
    }
}
