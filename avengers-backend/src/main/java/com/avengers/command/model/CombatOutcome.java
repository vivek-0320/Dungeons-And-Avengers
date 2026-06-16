package com.avengers.command.model;

// message is the roll-by-roll text handed to the narrator.
// The flags let the narrator and the controller react structurally.
public record CombatOutcome(
        boolean resolved,
        String message,
        int playerHpAfter,
        boolean playerDefeated,
        boolean roomCleared,
        boolean won
) {}
