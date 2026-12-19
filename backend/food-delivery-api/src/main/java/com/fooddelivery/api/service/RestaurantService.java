
package com.fooddelivery.api.service;

import com.fooddelivery.api.dto.AdminRestaurantCreateRequest;
import com.fooddelivery.api.dto.RestaurantResponse;
import com.fooddelivery.api.dto.RestaurantUpdateRequest;
import com.fooddelivery.api.entity.Restaurant;
import com.fooddelivery.api.exception.ResourceNotFoundException;
import com.fooddelivery.api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import com.fooddelivery.api.dto.AdminRestaurantCreateResponse;
import com.fooddelivery.api.entity.User;
import com.fooddelivery.api.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RestaurantService(RestaurantRepository restaurantRepository, UserRepository userRepository,
                             PasswordEncoder passwordEncoder) {
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Retrieves all active restaurants with their complete details.
     */
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findByIsActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Creates a new restaurant using all supplied restaurant details.
     *
     * @param request restaurant creation request
     * @return saved restaurant response
     */
    /**
     * Creates a restaurant and its primary owner account together.
     *
     * Both records are saved within one transaction. If either operation
     * fails, the entire transaction is rolled back.
     *
     * @param request restaurant and owner creation details
     * @return restaurant details and the owner's temporary credentials
     */
    @Transactional
    public AdminRestaurantCreateResponse createRestaurant(
            AdminRestaurantCreateRequest request) {

        // Step 1: Check whether the owner's email is already registered.
        if (userRepository.existsByEmail(request.getOwnerEmail())) {
            throw new IllegalArgumentException(
                    "An account with this email already exists"
            );
        }

        // Step 2: Generate a secure temporary password.
        String temporaryPassword = generateTemporaryPassword();

        // Step 3: Create the restaurant owner account.
        User owner = new User(
                request.getOwnerEmail(),
                passwordEncoder.encode(temporaryPassword),
                "RESTAURANT_OWNER"
        );

        owner.setFirstName(request.getOwnerFirstName());
        owner.setLastName(request.getOwnerLastName());
        owner.setMustChangePassword(true);

        // Step 4: Save the owner account.
        User savedOwner = userRepository.save(owner);

        // Step 5: Create the restaurant.
        Restaurant restaurant = new Restaurant();

        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setAddress(request.getAddress());
        restaurant.setImageUrl(request.getImageUrl());
        restaurant.setImageAlt(request.getImageAlt());
        restaurant.setCuisine(request.getCuisine());
        restaurant.setRating(request.getRating());
        restaurant.setDeliveryTime(request.getDeliveryTime());
        restaurant.setDistance(request.getDistance());
        restaurant.setPriceForOne(request.getPriceForOne());
        restaurant.setBadge(request.getBadge());
        restaurant.setDiscount(request.getDiscount());

        // Step 6: Establish the restaurant-owner relationship.
        restaurant.setOwner(savedOwner);
        savedOwner.setRestaurant(restaurant);

        // Step 7: Save the restaurant.
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        // Step 8: Return restaurant details and temporary credentials.
        return new AdminRestaurantCreateResponse(
                toResponse(savedRestaurant),
                savedOwner.getEmail(),
                temporaryPassword,
                "Restaurant and owner account created successfully"
        );
    }

    /**
     * Generates a cryptographically secure temporary password.
     *
     * @return a randomly generated 16-character password
     */
    private String generateTemporaryPassword() {

        String characters =
                "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
                        + "abcdefghijklmnopqrstuvwxyz"
                        + "0123456789"
                        + "@#$%&*!";

        SecureRandom secureRandom = new SecureRandom();

        StringBuilder password = new StringBuilder();

        for (int i = 0; i < 16; i++) {
            int index = secureRandom.nextInt(characters.length());

            password.append(characters.charAt(index));
        }

        return password.toString();
    }

    /**
     * Retrieves a restaurant by its unique ID.
     */
    public RestaurantResponse getRestaurantById(Long id) {

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant not found with id: " + id
                        )
                );

        return toResponse(restaurant);
    }

    /**
     * Updates the basic details of an existing restaurant.
     */
    public RestaurantResponse updateRestaurant(
            Long id,
            RestaurantUpdateRequest request) {

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant not found with id: " + id
                        )
                );

        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setAddress(request.getAddress());
        restaurant.setImageUrl(request.getImageUrl());

        Restaurant updatedRestaurant =
                restaurantRepository.save(restaurant);

        return toResponse(updatedRestaurant);
    }

    /**
     * Marks a restaurant as inactive without deleting its database record.
     */
    public RestaurantResponse deactivateRestaurant(Long id) {

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant not found with id: " + id
                        )
                );

        restaurant.setIsActive(false);

        Restaurant updatedRestaurant =
                restaurantRepository.save(restaurant);

        return toResponse(updatedRestaurant);
    }

    /**
     * Converts a Restaurant entity into a complete RestaurantResponse DTO.
     */
    private RestaurantResponse toResponse(Restaurant restaurant) {

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getAddress(),
                restaurant.getImageUrl(),
                restaurant.getImageAlt(),
                restaurant.getCuisine(),
                restaurant.getRating(),
                restaurant.getDeliveryTime(),
                restaurant.getDistance(),
                restaurant.getPriceForOne(),
                restaurant.getBadge(),
                restaurant.getDiscount(),
                restaurant.getIsActive()
        );
    }

    /**
     * Retrieves the restaurant assigned to the authenticated restaurant owner
     * after validating the owner's account and access permissions.
     *
     * @param ownerEmail email address of the authenticated user
     * @return restaurant assigned to the owner
     */
    @Transactional(readOnly = true)
    public Restaurant getOwnerRestaurant(String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Owner account not found")
                );

        if (!"RESTAURANT_OWNER".equals(owner.getRole())) {
            throw new RuntimeException("Access denied: Restaurant owner only");
        }

        if (Boolean.TRUE.equals(owner.getMustChangePassword())) {
            throw new RuntimeException(
                    "Please change your temporary password first"
            );
        }

        return java.util.Optional.ofNullable(owner.getRestaurant())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No restaurant is assigned to this owner"
                        )
                );
    }
}
