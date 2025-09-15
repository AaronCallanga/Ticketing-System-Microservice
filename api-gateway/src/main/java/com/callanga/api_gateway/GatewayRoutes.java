package com.callanga.api_gateway;

import org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
                                     .route(
                                             RequestPredicates.path("/api/v1/bookings/**"),
                                             HandlerFunctions.http("http://localhost:8081"))
                                     .filter(CircuitBreakerFilterFunctions.circuitBreaker("bookingServiceCB",
                                             URI.create("forward:/fallbackRoute")))

                                     // Inventory Service
                                     .route(RequestPredicates.path("/api/v1/inventories/**"),
                                             HandlerFunctions.http("http://localhost:8080"))
                                     .filter(CircuitBreakerFilterFunctions.circuitBreaker("inventoryServiceCB",
                                             URI.create("forward:/fallbackRoute")))

                                     .build();
        }


}
