package com.avengers.command.model;

public record ItemDefinition(
        String id,
        String name,
        ItemType type,
        int hpRestore,
        int energyRestore,
        int powerBonus
) {}
