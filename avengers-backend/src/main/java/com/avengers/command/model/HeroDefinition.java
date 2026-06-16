package com.avengers.command.model;

public record HeroDefinition(
        String name,
        int hp,
        int power,
        int agility,
        int defense,
        int energy,
        String special,              // SCAN | LIGHTNING_STRIKE | STEALTH
        String specialDescription,   // human-readable description of the special
        int specialCost,             // energy spent per use
        int specialCooldown,         // turns before it can be used again
        int attackBonus,             // weapon bonus to attack rolls (Thor's Mjolnir +2)
        int defensePierce,           // ignores this much enemy defense (Iron Man's repulsors)
        String onHitStatus,          // status applied on a qualifying normal hit (Widow's Bite)
        int onHitThreshold           // raw d20 needed to trigger onHitStatus (0 = never)
) {}
