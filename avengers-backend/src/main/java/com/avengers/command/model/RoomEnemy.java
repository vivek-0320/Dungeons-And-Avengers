package com.avengers.command.model;

// Static design data (a template). Optional numeric fields are boxed so they can be
// omitted in world.json (Jackson refuses to map a missing value onto a primitive).
public record RoomEnemy(
        String id,
        String name,
        int hp,
        int power,
        int defense,
        String onHitStatus,        // STUNNED | POISONED | null
        Integer onHitThreshold,    // raw d20 needed to apply onHitStatus (0 = never)
        String dropItem,           // item id added to inventory on death (null = none)
        Integer enrageBelowHp,     // enrage when currentHp <= this (0 = never)
        Integer enragedPower,      // attack power while enraged (0 = unchanged)
        Integer enragedAttacks,    // attacks per round while enraged (default 1)
        Integer blastThreshold,    // raw d20 >= this fires a fixed-damage blast (0 = never)
        Integer blastDamage,       // fixed damage of the blast, ignoring defense
        Boolean stealthVulnerable  // player gains +2 to hit if they used Stealth this session
) {
    public RoomEnemy {
        if (onHitThreshold == null) onHitThreshold = 0;
        if (enrageBelowHp == null) enrageBelowHp = 0;
        if (enragedPower == null) enragedPower = 0;
        if (enragedAttacks == null) enragedAttacks = 1;
        if (blastThreshold == null) blastThreshold = 0;
        if (blastDamage == null) blastDamage = 0;
        if (stealthVulnerable == null) stealthVulnerable = false;
    }
}
