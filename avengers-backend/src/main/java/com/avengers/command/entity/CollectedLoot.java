package com.avengers.command.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

// Records that a specific player has taken a specific floor item from a specific room, so it cannot be pickup up twice
@Entity
@Getter
@Setter
public class CollectedLoot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID playerId;
    private int level;
    private String roomId;
    private String itemId;

    public CollectedLoot() {}

    public CollectedLoot(UUID playerId, int level, String roomId, String itemId) {
        this.playerId = playerId;
        this.level = level;
        this.roomId = roomId;
        this.itemId = itemId;
    }
}
