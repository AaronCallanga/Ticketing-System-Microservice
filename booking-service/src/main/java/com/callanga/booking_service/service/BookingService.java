package com.callanga.booking_service.service;

import com.callanga.booking_service.client.InventoryServiceClient;
import com.callanga.booking_service.dto.BookingRequest;
import com.callanga.booking_service.dto.BookingResponse;
import com.callanga.booking_service.dto.EventInventoryResponse;
import com.callanga.booking_service.entity.Customer;
import com.callanga.booking_service.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final CustomerRepository customerRepository;
    private final InventoryServiceClient inventoryServiceClient;

    public BookingResponse createBooking(BookingRequest bookingRequest) {
        // Check if user exist
        final Customer customer = customerRepository.findById(bookingRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        // Check if there is enough inventory
        EventInventoryResponse eventInventoryResponse =
                inventoryServiceClient.getEventById(bookingRequest.getEventId());

        if (eventInventoryResponse.getCapacity() < bookingRequest.getTicketCount()) {
            throw new RuntimeException("Ticket limit exceeded");
        }
        // Create booking
        // Send booking to Order Service through kafka topic
        return BookingResponse.builder().build();
    }
}
