package com.callanga.inventory_service.controller;

import com.callanga.inventory_service.dto.EventInventoryResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventories")
public class InventoryController {

    @GetMapping("/events")
    public ResponseEntity<List<EventInventoryResponse>> inventoryGetAllEvents() {
        return inventoryService.getAllEvents();
    }
}
