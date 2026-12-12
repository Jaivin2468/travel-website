package com.travel.backend.dto;

import jakarta.validation.constraints.*;

public record ProfileRequest(
        @NotBlank String fullName,
        @NotBlank String homeCity,
        @Min(1) @Max(5) int heatTolerance,
        @Min(1) @Max(5) int coldTolerance,
        @Min(1) @Max(5) int humidityTolerance) {
}