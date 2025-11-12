package com.example.order_service.service;

import com.example.order_service.dto.UserRegistrationRequest;
import com.example.order_service.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {
    /*класс для работы с пользователями*/
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsernameOrEmail(String username, String email);
    User registerUser(UserRegistrationRequest registrationRequest);
}
