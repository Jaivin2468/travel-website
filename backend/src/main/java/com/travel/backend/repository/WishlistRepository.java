package com.travel.backend.repository;

import com.travel.backend.entity.WishlistItem;
import com.travel.backend.entity.WishlistType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<WishlistItem> findByUserIdAndTypeAndTargetId(Long userId, WishlistType type, Long targetId);
    void deleteByUserIdAndTypeAndTargetId(Long userId, WishlistType type, Long targetId);
}