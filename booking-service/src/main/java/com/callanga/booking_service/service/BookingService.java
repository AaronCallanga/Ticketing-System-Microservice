package com.callanga.booking_service.service;

import com.callanga.booking_service.client.InventoryServiceClient;
import com.callanga.booking_service.dto.BookingRequest;
import com.callanga.booking_service.dto.BookingResponse;
import com.callanga.booking_service.dto.EventInventoryResponse;
import com.callanga.booking_service.entity.Customer;
import com.callanga.booking_service.event.BookingEvent;
import com.callanga.booking_service.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.awt.print.Book;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final CustomerRepository customerRepository;
    private final InventoryServiceClient inventoryServiceClient;
    private final KafkaTemplate<String, BookingEvent> kafkaTemplate;

    public BookingResponse createBooking(BookingRequest bookingRequest) {
        // Check if user exist
        final Customer customer = customerRepository.findById(bookingRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Check if there is enough inventory
        EventInventoryResponse eventInventoryResponse =
                inventoryServiceClient.getEventById(bookingRequest.getEventId());
        log.info("Event Inventory Response: {}", eventInventoryResponse);
        if (eventInventoryResponse.getCapacity() < bookingRequest.getTicketCount()) {
            throw new RuntimeException("Ticket limit exceeded");
        }

        // Create booking
        BookingEvent bookingEvent = createBookingEvent(bookingRequest, customer, eventInventoryResponse);

        // Send booking to Order Service through kafka topic
        kafkaTemplate.send("booking", bookingEvent);
        log.info("Booking sent to Kafka: {}", bookingEvent);
        return BookingResponse.builder()
                .userId(bookingEvent.getUserId())
                .eventId(bookingEvent.getEventId())
                .ticketCount(bookingEvent.getTicketCount())
                .totalPrice(bookingEvent.getTotalPrice())
                .build();
    }

    private BookingEvent createBookingEvent(BookingRequest bookingRequest,
                                            Customer customer,
                                            EventInventoryResponse eventInventoryResponse) {
        return BookingEvent.builder()
                .userId(customer.getId())
                .eventId(bookingRequest.getEventId())
                .ticketCount(bookingRequest.getTicketCount())
                .totalPrice(eventInventoryResponse.getTicketPrice().multiply(BigDecimal.valueOf(bookingRequest.getTicketCount())))
                .build();
    }
}
