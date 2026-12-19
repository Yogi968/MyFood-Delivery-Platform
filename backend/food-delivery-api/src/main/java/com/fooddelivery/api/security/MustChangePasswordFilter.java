
package com.fooddelivery.api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.stereotype.Component;
import java.io.IOException;

/**
 * Blocks authenticated users from accessing protected APIs
 * until they change their temporary password.
 */
@Component
public class MustChangePasswordFilter extends OncePerRequestFilter {

    /**
     * Checks whether the authenticated user must change their password.
     * Only the password-change endpoint and OPTIONS requests are exempt.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String requestPath = request.getServletPath();

        boolean isPasswordChangeEndpoint =
                "/change-password".equals(requestPath);

        boolean isOptionsRequest =
                "OPTIONS".equalsIgnoreCase(request.getMethod());

        if (authentication != null
                && authentication.isAuthenticated()
                && Boolean.TRUE.equals(authentication.getDetails())
                && !isPasswordChangeEndpoint
                && !isOptionsRequest) {

            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"message\":\"Please change your temporary password before accessing other APIs.\"}"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}
