package com.fooddelivery.api.dto;

/**
 * Represents the response returned after an Admin
 * successfully creates a restaurant and its owner account.
 */
public class AdminRestaurantCreateResponse {

    private RestaurantResponse restaurant;
    private String ownerEmail;
    private String temporaryPassword;
    private String message;

    /**
     * Constructs the response with restaurant and owner credentials.
     */
    public AdminRestaurantCreateResponse(
            RestaurantResponse restaurant,
            String ownerEmail,
            String temporaryPassword,
            String message) {

        this.restaurant = restaurant;
        this.ownerEmail = ownerEmail;
        this.temporaryPassword = temporaryPassword;
        this.message = message;
    }

    public RestaurantResponse getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(RestaurantResponse restaurant) {
        this.restaurant = restaurant;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public void setOwnerEmail(String ownerEmail) {
        this.ownerEmail = ownerEmail;
    }

    public String getTemporaryPassword() {
        return temporaryPassword;
    }

    public void setTemporaryPassword(String temporaryPassword) {
        this.temporaryPassword = temporaryPassword;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}