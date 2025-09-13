package com.example.order_service.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class InventoryServiceClient {

    @Value("${inventory.service.url}")
    private String inventoryServiceUrl;

    private final RestTemplate restTemplate;

    public ResponseEntity<Void> updateInventory(Long eventId, Long ticketCount) {
        restTemplate.put(inventoryServiceUrl + "/event/{eventId}/capacity/{capacity}", null, eventId, ticketCount);
        return ResponseEntity.ok().build();
    }

}
