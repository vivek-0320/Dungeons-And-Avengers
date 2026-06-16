package com.avengers.command.dto;

public enum IntentType {
    ATTACK,     // strike an enemy (target optional)
    SPECIAL,    // the hero's signature ability
    MOVE,       // north / south / east / west
    PICK_UP,    // take one named item
    LOOT,       // take everything available in the room
    USE_ITEM,   // use a consumable or equip a weapon
    LOOK,       // inspect the room (enemies + loot)
    SAY,        // in-world speech / roleplay, no mechanical effect
    CANT,       // the chosen hero cannot do what was asked (reason carries why)
    CLARIFY     // could not be mapped to a legal action
}
