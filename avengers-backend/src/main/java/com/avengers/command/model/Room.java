package com.avengers.command.model;

import java.util.List;
import java.util.Map;

public record Room(
        String id,
        String name,
        String summary,
        Map<String, String> exits,        // direction -> target room id (same level)
        Map<String, String> lockedExits,  // direction -> required item id
        List<RoomEnemy> enemies,
        List<String> items,
        boolean levelExit                  // entering this room clears the level
) {
    public Room {
        exits = exits == null ? Map.of() : exits;
        lockedExits = lockedExits == null ? Map.of() : lockedExits;
        enemies = enemies == null ? List.of() : enemies;
        items = items == null ? List.of() : items;
    }
}
