package com.callanga.booking_service.client;

import com.callanga.booking_service.dto.EventInventoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class InventoryServiceClient {

    @Value("${inventory.service.url}")
    private String inventoryServiceUrl;

    private final RestTemplate restTemplate;

    public EventInventoryResponse getEventById(Long eventId) {
        return restTemplate.getForObject(inventoryServiceUrl + "/events/{eventId}", EventInventoryResponse.class, eventId);
    }
}
