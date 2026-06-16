package com.avengers.command.ability;

// One hero special ability. Implementations are Spring @Components, auto-discovered by
// CombatService. Adding a new ability = add one class; the engine never changes.
public interface SpecialAbility {

    // Must match HeroDefinition.special() (case-insensitive), e.g. "LIGHTNING_STRIKE".
    String key();

    // Execute the effect against the live combat state. Return true to skip the enemy turn
    // this round (e.g. Stealth); false if enemies should still retaliate.
    boolean execute(AbilityContext ctx);
}
