package com.callanga.inventory_service.service;

import com.callanga.inventory_service.dto.EventInventoryResponse;
import com.callanga.inventory_service.dto.VenueInventoryResponse;
import com.callanga.inventory_service.entity.Event;
import com.callanga.inventory_service.entity.Venue;
import com.callanga.inventory_service.repository.EventRepository;
import com.callanga.inventory_service.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService { // should return entity not dtos, but for the sake of simplicity do dto

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;

    public List<EventInventoryResponse> getAllEvents() {
        List<Event> events = eventRepository.findAll();

        // Can create your own mapper
        return events.stream().map(event -> EventInventoryResponse.builder()
                .event(event.getName())
                .capacity(event.getLeftCapacity())
                .venue(event.getVenue())
                .build())
                .collect(Collectors.toList());
    }


    public VenueInventoryResponse getVenueInformationById(Long venueId) {
        Venue venue = venueRepository.findById(venueId)
                                     .orElseThrow(() -> new RuntimeException("Venue does not exist: " + venueId));

        return VenueInventoryResponse.builder()
                .venueId(venue.getId())
                .totalCapacity(venue.getTotalCapacity())
                .venueName(venue.getName())
                .build();
    }

    public EventInventoryResponse getEventById(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event don't exist"));
        return EventInventoryResponse.builder()
                .eventId(event.getId())
                .event(event.getName())
                .capacity(event.getLeftCapacity())
                .venue(event.getVenue())
                .ticketPrice(event.getTicketPrice())
                .build();
    }

    public void updateEventCapacity(Long eventId, Long ticketBooked) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event don't exist"));
        event.setLeftCapacity(event.getLeftCapacity() - ticketBooked);
        eventRepository.save(event);
        log.info("Updated event capacity for event id: {} with tickets booked: {}", eventId, ticketBooked);
    }
}
