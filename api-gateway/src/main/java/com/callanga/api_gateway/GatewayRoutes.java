package com.callanga.api_gateway;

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

@Configuration
public class GatewayRoutes {

    @Bean
    public RouterFunction<ServerResponse> routes() {
        return GatewayRouterFunctions.route("gateway-routes")
                                     // Booking Service
                                     .route(RequestPredicates.path("/api/v1/bookings/**"),
                                             HandlerFunctions.http("http://localhost:8081"))
                                     .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                                             "bookingServiceCB", URI.create("forward:/fallback/bookings")))

                                     // Inventory Service
                                     .route(RequestPredicates.path("/api/v1/inventories/**"),
                                             HandlerFunctions.http("http://localhost:8080"))
                                     .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                                             "inventoryServiceCB", URI.create("forward:/fallback/inventories")))

                                     .build();
    }

    // Fallback routes (supporting all methods)
    @Bean
    public RouterFunction<ServerResponse> fallbackRoutes() {
        return GatewayRouterFunctions.route("fallbackRoutes")
                                     .route(RequestPredicates.all().and(RequestPredicates.path("/fallback/bookings")),
                                             request -> ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                                                                      .body("Booking service is currently unavailable"))
                                     .route(RequestPredicates.all().and(RequestPredicates.path("/fallback/inventories")),
                                             request -> ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                                                                      .body("Inventory service is currently unavailable"))
                                     .build();
    }
}
