package com.example.order_service.config;

import com.example.order_service.filter.JwtFilter;
import com.example.order_service.service.JwtService;
import com.example.order_service.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

@Configuration
public class JwtFilterConfig {

    @Bean
    public JwtFilter jwtFilter(JwtService jwtService, @Lazy UserService userService) {
        return new JwtFilter(jwtService, userService);
    }
}
