package edu.capstone.security;

import java.io.IOException;
import java.util.Objects;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

final class GatewayIdentityHeaderFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            var jwt = jwtAuthentication.getToken();
            if (!Objects.equals(jwt.getSubject(), request.getHeader("X-User-Id"))
                    || !Objects.equals(jwt.getClaimAsString("role"), request.getHeader("X-User-Role"))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Identity headers do not match the bearer token");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
