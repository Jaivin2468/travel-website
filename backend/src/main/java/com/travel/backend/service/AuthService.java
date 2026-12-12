package com.travel.backend.service;

import com.travel.backend.dto.*;
import com.travel.backend.entity.User;
import com.travel.backend.repository.UserRepository;
import com.travel.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        User u = new User();
        u.setFullName(r.fullName().trim());
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(r.password()));
        u.setHomeCity(r.homeCity().trim());
        u.setHeatTolerance(r.heatTolerance());
        u.setColdTolerance(r.coldTolerance());
        u.setHumidityTolerance(r.humidityTolerance());
        userRepository.save(u);
        return new AuthResponse(jwtService.generateToken(u), UserResponse.from(u));
    }

    public AuthResponse login(LoginRequest r) {
        String email = r.email().trim().toLowerCase();
        User u = userRepository.findByEmail(email)
                .filter(x -> passwordEncoder.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return new AuthResponse(jwtService.generateToken(u), UserResponse.from(u));
    }

    public UserResponse me(String email) {
        return UserResponse.from(find(email));
    }

    public UserResponse updateProfile(String email, ProfileRequest r) {
        User u = find(email);
        u.setFullName(r.fullName().trim());
        u.setHomeCity(r.homeCity().trim());
        u.setHeatTolerance(r.heatTolerance());
        u.setColdTolerance(r.coldTolerance());
        u.setHumidityTolerance(r.humidityTolerance());
        return UserResponse.from(userRepository.save(u));
    }

    private User find(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}