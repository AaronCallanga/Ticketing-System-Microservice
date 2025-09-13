package com.callanga.inventory_service.controller;

import com.callanga.inventory_service.dto.EventInventoryResponse;
import com.callanga.inventory_service.dto.VenueInventoryResponse;
import com.callanga.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/events")
    public ResponseEntity<List<EventInventoryResponse>> inventoryGetAllEvents() {
        return ResponseEntity.ok(inventoryService.getAllEvents());
    }

    @GetMapping("/events/{eventId}")
    public ResponseEntity<EventInventoryResponse> inventoryGetEventById(@PathVariable("eventId") Long eventId) {
        return ResponseEntity.ok(inventoryService.getEventById(eventId));
    }

    @GetMapping("/venues/{venueId}")
    public ResponseEntity<VenueInventoryResponse> inventoryByVenueId(@PathVariable Long venueId) {
        return ResponseEntity.ok(inventoryService.getVenueInformationById(venueId));
    }

    @PutMapping("/event/{eventId}/capacity/{capacity}")
    public ResponseEntity<Void> updateEventCapacity(
            @PathVariable(name = "eventId") Long eventId,
            @PathVariable(name = "capacity") Long ticketBooked) {
        inventoryService.updateEventCapacity(eventId, ticketBooked);
        return ResponseEntity.ok().build();
    }
}
