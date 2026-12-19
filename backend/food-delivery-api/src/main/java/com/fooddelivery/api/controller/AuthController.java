package com.fooddelivery.api.controller;

import com.fooddelivery.api.dto.*;
import com.fooddelivery.api.entity.Restaurant;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import com.fooddelivery.api.repository.UserRepository;
import com.fooddelivery.api.entity.User;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.fooddelivery.api.service.JwtService;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import java.util.Map;

@RestController
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Authenticates a user and generates a JWT containing their role.
     *
     * @param request user login credentials
     * @return authentication response with token, role and password status
     */
    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {

        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if (userOptional.isEmpty() ||
                !passwordEncoder.matches(
                        request.getPassword(),
                        userOptional.get().getPassword())) {

            return new LoginResponse(
                    null,
                    null,
                    "Invalid email or password",
                    null,
                    null,
                    null,
                    null,
                    null
            );
        }

        User user = userOptional.get();

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole()
        );

        String redirectUrl = null;

        if ("ADMIN".equals(user.getRole())) {
            redirectUrl = "/admin/dashboard";
        } else if ("RESTAURANT_OWNER".equals(user.getRole())) {
            redirectUrl = "/owner/menu-items";
        }

        RestaurantResponse restaurantResponse = null;

        if ("RESTAURANT_OWNER".equals(user.getRole())) {

            Restaurant restaurant = user.getRestaurant();

            if (restaurant == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No restaurant is assigned to this owner"
                );
            }

            restaurantResponse = new RestaurantResponse(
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

        return new LoginResponse(
                user.getId(),
                user.getEmail(),
                "Login successful",
                token,
                user.getRole(),
                user.getMustChangePassword(),
                redirectUrl,
                restaurantResponse
        );
    }

    /**
     * Registers a new customer account.
     *
     * @param request validated registration details
     * @return confirmation containing the new user's ID and email
     */
    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody AuthRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists"
            );
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("CUSTOMER");
        user.setMustChangePassword(false);
        User savedUser = userRepository.save(user);

        return new AuthResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                "Registration successful"
        );
    }

    /**
     * Allows an authenticated user to change their password.
     *
     * Verifies the current password, validates the new password,
     * saves its encoded value and disables mandatory password change.
     *
     * @param request current and new password details
     * @param authentication authenticated user's security information
     * @return password change confirmation
     */
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        // Step 1: Identify the currently authenticated user.
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User account not found"
                ));

        // Step 2: Verify the current password.
        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect"
            );
        }

        // Step 3: Check whether the new passwords match.
        if (!request.getNewPassword().equals(
                request.getConfirmNewPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password and confirmation password do not match"
            );
        }

        // Step 4: Prevent reusing the current password.
        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different from the current password"
            );
        }

        // Step 5: Encode and update the new password.
        user.setPassword(
                passwordEncoder.encode(request.getNewPassword())
        );

        // Step 6: Disable mandatory password change.
        user.setMustChangePassword(false);

        // Step 7: Save the updated user account.
        userRepository.save(user);

        // Step 8: Return success response.
        return ResponseEntity.ok(
                Map.of("message", "Password changed successfully")
        );
    }
}