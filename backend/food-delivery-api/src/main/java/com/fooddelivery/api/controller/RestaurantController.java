package com.fooddelivery.api.controller;

import com.fooddelivery.api.dto.RestaurantResponse;
import com.fooddelivery.api.service.RestaurantService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles public restaurant browsing operations.
 */
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    /**
     * Retrieves all active restaurants.
     */
    @GetMapping
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    /**
     * Retrieves a restaurant using its unique ID.
     */
    @GetMapping("/{id}")
    public RestaurantResponse getRestaurantById(
            @PathVariable Long id) {

        return restaurantService.getRestaurantById(id);
    }
}