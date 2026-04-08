package com.foodshare.security;

import com.foodshare.service.JwtProvider;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtFilter extends OncePerRequestFilter {
    private final JwtProvider jwtProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String authHeader = request.getHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                if (jwtProvider.validateToken(token)) {
                    Claims claims = jwtProvider.getClaimsFromToken(token);
                    if (claims != null) {
                        String userId = claims.getSubject();
                        String email = claims.get("email", String.class);
                        String role = claims.get("role", String.class);

                        request.setAttribute("userId", userId);
                        request.setAttribute("email", email);
                        request.setAttribute("userRole", role);
                    }
                }
            }
        } catch (Exception e) {
            log.error("JWT Filter error", e);
        }

        filterChain.doFilter(request, response);
    }
}
