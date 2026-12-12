package com.travel.backend.dto;

import com.travel.backend.dto.CatalogDtos.HotelResponse;
import com.travel.backend.dto.CatalogDtos.RoomResponse;
import com.travel.backend.entity.WishlistType;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public final class ExploreDtos {
    private ExploreDtos() {
    }

    public record HotelCompare(HotelResponse hotel, List<RoomResponse> rooms, Double distanceFromCentreKm) {
    }

    public record WishlistRequest(@NotNull WishlistType type, @NotNull Long targetId) {
    }

    public record WishlistEntry(
            Long id, WishlistType type, Long targetId, String name, Long destinationId,
            String destinationName, String category, Integer stars, Integer price) {
    }
}