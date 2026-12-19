package com.fooddelivery.api.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    // JWT expiration time: 1 hour.
    private final long expirationTime = 1000 * 60 * 60;

    /**
     * Generates the cryptographic signing key from the configured secret.
     *
     * @return secret key used to sign and verify JWT tokens
     */
    private SecretKey getSigningKey() {

        return Keys.hmacShaKeyFor(
                secretKey.getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * Generates a JWT containing the user's email and role.
     *
     * This method is retained for compatibility with existing callers.
     *
     * @param email authenticated user's email
     * @param role authenticated user's role
     * @return signed JWT token
     */
    public String generateToken(String email, String role) {

        return generateToken(email, role, false);
    }

    /**
     * Generates a JWT containing user identity, role and password status.
     *
     * @param email authenticated user's email
     * @param role authenticated user's role
     * @param mustChangePassword whether the user must change their password
     * @return signed JWT token
     */
    public String generateToken(
            String email,
            String role,
            boolean mustChangePassword) {

        Date now = new Date();

        Date expiration = new Date(
                now.getTime() + expirationTime
        );

        return Jwts.builder()

                // Identifies the user.
                .subject(email)

                // Stores the user's authorization role.
                .claim("role", role)

                // Stores the mandatory password-change status.
                .claim("mustChangePassword", mustChangePassword)

                // Records token creation time.
                .issuedAt(now)

                // Defines token expiration.
                .expiration(expiration)

                // Digitally signs the JWT.
                .signWith(getSigningKey())

                .compact();
    }

    /**
     * Validates a JWT signature and expiration.
     *
     * @param token JWT received from the client
     * @return verified JWT claims
     */
    public Claims validateToken(String token) {

        return Jwts.parser()

                .verifyWith(getSigningKey())

                .build()

                .parseSignedClaims(token)

                .getPayload();
    }
}