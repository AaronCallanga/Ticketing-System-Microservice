package com.callanga.api_gateway.routes;

import org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.net.URI;

import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.setPath;

@Configuration
public class InventoryGatewayConfig {

    @Bean
    public RouterFunction<ServerResponse> inventoryRoutes() {
        return GatewayRouterFunctions.route("inventory-routes")
                                     .route(
                                             RequestPredicates.path("/api/v1/inventories/**"),
                                             HandlerFunctions.http("http://localhost:8080"))
                                     .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                                             "inventoryServiceCB", URI.create("forward:/fallback/inventories")))
                                     .build();
    }

    @Bean
    public RouterFunction<ServerResponse> inventoryFallback() {
        return GatewayRouterFunctions.route("inventory-fallback")
                                     .route(RequestPredicates.path("/fallback/inventories"),
                                             request -> ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                                                                      .body("Inventory service is currently unavailable"))
                                     .build();
    }

    @Bean
    public RouterFunction<ServerResponse> inventoryServiceApiDocs() {
        return GatewayRouterFunctions.route("inventory-service-api-docs")
                                     .route(RequestPredicates.path("/docs/inventoryservice/v3/api-docs"),
                                             HandlerFunctions.http("http://localhost:8080"))
                                     .filter(setPath("/v3/api-docs"))
                                     .build();
    }
}
