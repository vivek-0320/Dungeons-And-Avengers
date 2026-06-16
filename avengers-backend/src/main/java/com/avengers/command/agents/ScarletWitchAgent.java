package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class ScarletWitchAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Scarlet Witch"; }
    @Override public String getSystemPrompt() { return "Wanda Maximoff, wielder of Chaos Magic."; }
    @Override public String getCapabilities() {
        return """
               CAN: project powerful telekinetic blasts, create impenetrable force fields, levitate, 
               manipulate minds, and alter reality on a localized scale via hexes. 
               Signature power: CHAOS MAGIC.
               CANNOT: engage in physical hand-to-hand combat, lift heavy objects physically, or hack tech.
               """;
    }
}
