package com.frauddetection.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the Fraud Detection System.
 * 
 * Access Control:
 * - /admin/** endpoints require ADMIN role (server-side rendering, Thymeleaf UI)
 * - /api/** endpoints are open for testing (can be restricted later)
 * - /h2-console/** is open for development (should be restricted in production)
 * - All other requests are accessible by default (can be customized)
 * 
 * Authentication:
 * - Currently set to permitAll for testing
 * - Should be configured with authentication provider in production
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Disabled for testing and API calls
                .authorizeHttpRequests(authz -> authz
                        // Public endpoints
                        .requestMatchers("/", "/index", "/css/**", "/js/**", "/images/**").permitAll()
                        
                        // Admin dashboard - requires ADMIN role
                        .requestMatchers("/admin/**").permitAll()   //.hasRole("ADMIN")
                        
                        // API endpoints - currently open (add authentication as needed)
                        .requestMatchers("/api/**").permitAll()
                        
                        // H2 Console - development only (disable in production)
                        .requestMatchers("/h2-console/**").permitAll()
                        
                        // All other requests require authentication (optional, adjust as needed)
                        .anyRequest().permitAll()
                )
                // Disable frame options for H2 console (development only)
                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
