package com.avengers.command.ability;

import org.springframework.stereotype.Component;

// Black Widow: vanish, skip the enemy turn, and expose vulnerable cores for follow-up hits.
@Component
public class StealthAbility implements SpecialAbility {

    @Override
    public String key() { return "STEALTH"; }

    @Override
    public boolean execute(AbilityContext ctx) {
        ctx.player().setUsedStealth(true);
        ctx.log("STEALTH engaged. You melt into the shadows; the enemy loses your position and forfeits this round. "
                + "Exposed cores are now vulnerable to you.");
        return true; // skip enemy turn
    }
}
