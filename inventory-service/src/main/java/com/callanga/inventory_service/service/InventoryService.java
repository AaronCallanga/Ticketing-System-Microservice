package com.callanga.inventory_service.service;

import com.callanga.inventory_service.dto.EventInventoryResponse;
import com.callanga.inventory_service.dto.VenueInventoryResponse;
import com.callanga.inventory_service.entity.Event;
import com.callanga.inventory_service.entity.Venue;
import com.callanga.inventory_service.repository.EventRepository;
import com.callanga.inventory_service.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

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
}
