package com.travel.backend.service;

import com.travel.backend.dto.ExploreDtos.WishlistEntry;
import com.travel.backend.dto.ExploreDtos.WishlistRequest;
import com.travel.backend.entity.User;
import com.travel.backend.entity.WishlistItem;
import com.travel.backend.entity.WishlistType;
import com.travel.backend.repository.*;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class WishlistService {
    private final WishlistRepository items;
    private final UserRepository users;
    private final HotelRepository hotels;
    private final PlaceRepository places;
    private final RoomRepository rooms;

    @Transactional(readOnly = true)
    public List<WishlistEntry> list(String email) {
        User u = user(email);
        List<WishlistEntry> result = new ArrayList<>();
        for (WishlistItem item : items.findByUserIdOrderByCreatedAtDesc(u.getId())) {
            WishlistEntry entry = toEntry(item);
            if (entry != null) result.add(entry);   // skip items that were deleted by the admin
        }
        return result;
    }

    @Transactional
    public WishlistEntry add(String email, WishlistRequest r) {
        User u = user(email);
        boolean exists = r.type() == WishlistType.HOTEL
                ? hotels.existsById(r.targetId()) : places.existsById(r.targetId());
        if (!exists) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found");

        WishlistItem item = items.findByUserIdAndTypeAndTargetId(u.getId(), r.type(), r.targetId())
                .orElseGet(() -> {
                    WishlistItem n = new WishlistItem();
                    n.setUser(u);
                    n.setType(r.type());
                    n.setTargetId(r.targetId());
                    return items.save(n);
                });
        return toEntry(item);
    }

    @Transactional
    public void remove(String email, WishlistType type, Long targetId) {
        items.deleteByUserIdAndTypeAndTargetId(user(email).getId(), type, targetId);
    }

    private WishlistEntry toEntry(WishlistItem item) {
        if (item.getType() == WishlistType.HOTEL) {
            return hotels.findById(item.getTargetId())
                    .map(h -> new WishlistEntry(item.getId(), item.getType(), h.getId(), h.getName(),
                            h.getDestination().getId(), h.getDestination().getName(), null,
                            h.getStars(), rooms.minPrice(h.getId())))
                    .orElse(null);
        }
        return places.findById(item.getTargetId())
                .map(p -> new WishlistEntry(item.getId(), item.getType(), p.getId(), p.getName(),
                        p.getDestination().getId(), p.getDestination().getName(), p.getCategory().name(),
                        null, p.getTicketPrice()))
                .orElse(null);
    }

    private User user(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}