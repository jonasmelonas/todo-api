package com.example.todo.list.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/register", "/login").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(handling -> handling
                .authenticationEntryPoint((request, response, ex) -> {
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    String message = ex.getMessage() != null ? ex.getMessage() : "Unauthorized";
                    String jsonResponse = "{\"error\":\"" + message + "\"}";
                    response.getWriter().write(jsonResponse);
                    if (response.getStatus() == HttpServletResponse.SC_OK) {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    }
                })
            );
        return http.build();
    }
}