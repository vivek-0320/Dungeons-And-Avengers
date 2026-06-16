package com.avengers.command.model;

public enum MoveStatus {
    MOVED,      // walked into a normal room
    BLOCKED,    // no exit in that direction
    LOCKED,     // exit exists but the player lacks the required item
    LEVEL_UP,   // entered an exit room; advanced to the next level
    VICTORY,    // entered the final exit room; game complete
    ERROR       // player or room not found in the world
}
