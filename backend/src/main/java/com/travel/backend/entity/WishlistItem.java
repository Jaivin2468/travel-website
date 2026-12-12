package com.travel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wishlist_item",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "item_type", "target_id"}))
@Getter
@Setter
@NoArgsConstructor
public class WishlistItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false)
    private WishlistType type;

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    private LocalDateTime createdAt = LocalDateTime.now();
}