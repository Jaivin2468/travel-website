package com.travel.backend.controller;

import com.travel.backend.dto.ExploreDtos.WishlistEntry;
import com.travel.backend.dto.ExploreDtos.WishlistRequest;
import com.travel.backend.entity.WishlistType;
import com.travel.backend.service.WishlistService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {
    private final WishlistService wishlist;

    @GetMapping
    public List<WishlistEntry> list(Authentication auth) {
        return wishlist.list(auth.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WishlistEntry add(Authentication auth, @Valid @RequestBody WishlistRequest request) {
        return wishlist.add(auth.getName(), request);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(Authentication auth, @RequestParam WishlistType type, @RequestParam Long targetId) {
        wishlist.remove(auth.getName(), type, targetId);
    }
}