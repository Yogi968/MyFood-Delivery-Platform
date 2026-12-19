package com.fooddelivery.api.controller;

import com.fooddelivery.api.dto.AdminRestaurantCreateRequest;
import com.fooddelivery.api.dto.AdminRestaurantCreateResponse;
import com.fooddelivery.api.dto.RestaurantResponse;
import com.fooddelivery.api.dto.RestaurantUpdateRequest;
import com.fooddelivery.api.service.RestaurantService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Handles administrative restaurant management operations.
 */
@RestController
@RequestMapping("/api/admin/restaurants")
public class AdminRestaurantController {

    private final RestaurantService restaurantService;

    public AdminRestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    /**
     * Creates a restaurant and its primary owner account.
     */
    @PostMapping
    public ResponseEntity<AdminRestaurantCreateResponse> createRestaurant(
            @Valid @RequestBody AdminRestaurantCreateRequest request) {

        AdminRestaurantCreateResponse response =
                restaurantService.createRestaurant(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Updates an existing restaurant.
     */
    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponse> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody RestaurantUpdateRequest request) {

        RestaurantResponse response =
                restaurantService.updateRestaurant(id, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Deactivates a restaurant without deleting its database record.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<RestaurantResponse> deactivateRestaurant(
            @PathVariable Long id) {

        RestaurantResponse response =
                restaurantService.deactivateRestaurant(id);

        return ResponseEntity.ok(response);
    }
}