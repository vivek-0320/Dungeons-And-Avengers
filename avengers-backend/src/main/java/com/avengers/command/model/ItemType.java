package com.avengers.command.model;

public enum ItemType {
    CONSUMABLE, // can be used: restores HP / energy
    WEAPON,     // can be equipped: modifies stats
    QUEST       // carried only; cannot be used
}
