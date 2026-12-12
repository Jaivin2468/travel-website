package com.travel.backend.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank String fullName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, message = "must be at least 6 characters") String password,
        @NotBlank String homeCity,
        @Min(1) @Max(5) int heatTolerance,
        @Min(1) @Max(5) int coldTolerance,
        @Min(1) @Max(5) int humidityTolerance) {
}