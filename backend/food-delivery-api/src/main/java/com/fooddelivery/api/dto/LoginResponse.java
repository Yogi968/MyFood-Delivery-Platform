package com.fooddelivery.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponse {

    private Long id;
    private String email;
    private String message;
    private String token;
    private String role;
    private Boolean mustChangePassword;
    // Role-based navigation details
    private String redirectUrl;

    // Restaurant assigned to the logged-in restaurant owner
    private RestaurantResponse restaurant;

    public LoginResponse(
            Long id,
            String email,
            String message,
            String token,
            String role,
            Boolean mustChangePassword,
            String redirectUrl,
            RestaurantResponse restaurant) {

        this.id = id;
        this.email = email;
        this.message = message;
        this.token = token;
        this.role = role;
        this.mustChangePassword = mustChangePassword;
        this.redirectUrl = redirectUrl;
        this.restaurant = restaurant;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Boolean getMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(Boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    public String getEmail() {
        return email;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    /**
     * Returns the frontend navigation path based on the user's role.
     */
    public String getRedirectUrl() {
        return redirectUrl;
    }

    /**
     * Sets the frontend navigation path.
     */
    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    /**
     * Returns the restaurant assigned to the authenticated owner.
     */
    public RestaurantResponse getRestaurant() {
        return restaurant;
    }

    /**
     * Sets the restaurant assigned to the authenticated owner.
     */
    public void setRestaurant(RestaurantResponse restaurant) {
        this.restaurant = restaurant;
    }
}