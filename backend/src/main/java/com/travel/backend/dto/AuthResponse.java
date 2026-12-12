package com.travel.backend.dto;

public record AuthResponse(String token, UserResponse user) {
}