package com.example.backend.config;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.backend.util.JwtUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.logging.Logger;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = Logger.getLogger(JwtAuthenticationFilter.class.getName());

    private static final List<String> EXCLUDED_PATHS = List.of(
            "/api/auth/",
            "/api/workspaces/invitations/**",
            "/ping",
            "/actuator/health");

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        logger.info("Processing request: " + path);

        // Bỏ qua các endpoint công khai
        if (EXCLUDED_PATHS.stream().anyMatch(path::startsWith)) {
            logger.info("Skipping JWT filter for public endpoint: " + path);
            filterChain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");
        logger.info("Authorization Header: " + header);
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                String email = jwtUtil.getEmailFromToken(token);
                Long userId = jwtUtil.getUserIdFromToken(token);
                logger.info("Email from token: " + email + ", userId: " + userId);
                if (email != null && userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    if (jwtUtil.validateToken(token, email)) {
                        // List<String> roles = jwtUtil.getRolesFromToken(token);
                        // logger.info("Roles: " + roles);
                        // List<SimpleGrantedAuthority> authorities = roles.stream()
                        // .map(SimpleGrantedAuthority::new)
                        // .collect(Collectors.toList());

                        CustomUserDetails customUserDetails = new CustomUserDetails(userId, email);
                        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                customUserDetails, null, customUserDetails.getAuthorities());
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    } else {
                        logger.warning("Invalid token for email: " + email);
                    }
                }
            } catch (Exception e) {
                logger.severe("Token validation error: " + e.getMessage());
            }
        } else {
            logger.warning("No valid Bearer token found in request");
        }
        filterChain.doFilter(request, response);
    }
}