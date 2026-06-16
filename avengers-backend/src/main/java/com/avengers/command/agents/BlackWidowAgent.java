package com.avengers.command.agents;

import org.springframework.stereotype.Component;

@Component
public class BlackWidowAgent implements AvengerAgent {
    @Override public String getRegistryName() { return "Black Widow"; }
    @Override public String getSystemPrompt() { return "Natasha Romanoff, master spy."; }
    @Override public String getCapabilities() {
        return """
               CAN: move unseen, infiltrate, disarm and outmaneuver foes, use gadgets and Widow's Bite,
               and read a room instantly. Signature power: STEALTH.
               CANNOT: fly, lift enormous weights, fire energy blasts, or summon weather. Her edge is
               skill and stealth, not raw power.
               """;
    }
}
