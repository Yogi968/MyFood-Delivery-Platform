package com.fooddelivery.api.security;

import com.fooddelivery.api.service.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;
import java.io.IOException;

/**
 * Intercepts incoming HTTP requests and authenticates users using JWT.
 *
 * Extracts the user's email, role and mandatory password-change status
 * from the validated JWT and stores the authentication in Spring Security.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    /**
     * Injects JwtService for JWT validation.
     */
    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    /**
     * Processes each incoming request and validates its JWT, if present.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // Step 1: Read the Authorization header.
        String authorizationHeader =
                request.getHeader("Authorization");

        // Step 2: Continue if the request has no Bearer token.
        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        // Step 3: Extract the token after the "Bearer " prefix.
        String token = authorizationHeader.substring(7);

        try {

            // Step 4: Validate the token and retrieve its claims.
            Claims claims = jwtService.validateToken(token);

            // Step 5: Extract user information from the JWT.
            String email = claims.getSubject();

            String role = claims.get("role", String.class);

            Boolean mustChangePassword =
                    claims.get("mustChangePassword", Boolean.class);

            // Step 6: Create the user's granted authority.
            SimpleGrantedAuthority authority =
                    new SimpleGrantedAuthority("ROLE_" + role);

            // Step 7: Create an authenticated Spring Security object.
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(authority)
                    );

            // Step 8: Attach password-change status as authentication details.
            authentication.setDetails(mustChangePassword);

            // Step 9: Store authentication in Spring Security context.
            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (Exception exception) {

            // Reject invalid, expired or malformed JWTs.
            SecurityContextHolder.clearContext();

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // Step 10: Continue processing the request.
        filterChain.doFilter(request, response);
    }
}