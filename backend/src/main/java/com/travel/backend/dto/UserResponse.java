package com.travel.backend.dto;

import com.travel.backend.entity.User;

public record UserResponse(
        Long id, String fullName, String email, String role, String homeCity,
        int heatTolerance, int coldTolerance, int humidityTolerance) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(),
                u.getHomeCity(), u.getHeatTolerance(), u.getColdTolerance(), u.getHumidityTolerance());
    }
}